(ns lemoria.utils
  "Utility helpers for deterministic text processing and timestamps."
  (:require [clojure.string :as str]))

(def stopwords
  #{"this" "that" "with" "from" "have" "will" "what" "would" "there"
    "could" "about" "para" "como" "esto" "esta" "este" "pero" "porque"
    "the" "and" "you" "your" "just" "into" "over" "then" "them"})

(defn now-iso []
  (str (java.time.OffsetDateTime/now java.time.ZoneOffset/UTC)))

(defn parse-time [s]
  (java.time.OffsetDateTime/parse s))

(defn days-between [from-ts to-ts]
  (let [from (parse-time from-ts)
        to (parse-time to-ts)]
    (/ (max 0 (.toHours (java.time.Duration/between from to))) 24.0)))

(defn normalize-token [token]
  (-> token
      str/lower-case
      (str/replace #"[^\p{L}\p{N}-]" "")
      str/trim))

(defn tokenize
  ([text] (tokenize text 4))
  ([text min-len]
   (->> (str/split (or text "") #"\s+")
        (map normalize-token)
        (filter #(>= (count %) min-len))
        (remove stopwords)
        (remove str/blank?))))

(defn truncate [s max-chars]
  (if (<= (count s) max-chars)
    s
    (str (subs s 0 (max 0 (- max-chars 3))) "...")))

(defn safe-double [n default]
  (try
    (double n)
    (catch Exception _ default)))
