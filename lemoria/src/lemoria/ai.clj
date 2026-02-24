(ns lemoria.ai
  "LLM provider abstraction (OpenAI default)."
  (:require [clojure.data.json :as json]))

(defprotocol LLMClient
  (ask! [client prompt]))

(defn- http-post-json [{:keys [url token body]}]
  (let [client (java.net.http.HttpClient/newHttpClient)
        req (-> (java.net.http.HttpRequest/newBuilder)
                (.uri (java.net.URI/create url))
                (.header "Content-Type" "application/json")
                (.header "Authorization" (str "Bearer " token))
                (.POST (java.net.http.HttpRequest$BodyPublishers/ofString (json/write-str body)))
                .build)
        resp (.send client req (java.net.http.HttpResponse$BodyHandlers/ofString))
        status (.statusCode resp)
        body-str (.body resp)]
    (if (<= 200 status 299)
      (json/read-str body-str :key-fn keyword)
      (throw (ex-info "HTTP error from LLM provider" {:status status :body body-str}))))

(defrecord OpenAIClient [config]
  LLMClient
  (ask! [_ prompt]
    (let [api-key (System/getenv (get-in config [:llm :api-key-env] "OPENAI_API_KEY"))
          model (get-in config [:llm :model])
          base (get-in config [:llm :api-base])]
      (when-not (seq api-key)
        (throw (ex-info "Missing API key in environment" {:env (get-in config [:llm :api-key-env])})))
      (let [payload {:model model
                     :messages [{:role "system" :content "You are a focused cognitive copilot."}
                                {:role "user" :content prompt}]
                     :temperature (get-in config [:llm :temperature] 0.2)
                     :max_tokens (get-in config [:llm :max-tokens] 500)}
            resp (http-post-json {:url (str base "/chat/completions")
                                  :token api-key
                                  :body payload})]
        (get-in resp [:choices 0 :message :content] "")))))

(defn build-client [config]
  (case (get-in config [:llm :provider])
    :openai (->OpenAIClient config)
    (throw (ex-info "Unsupported provider" {:provider (get-in config [:llm :provider])}))))
