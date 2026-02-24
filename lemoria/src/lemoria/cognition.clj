(ns lemoria.cognition
  "Pure cognitive orchestration: create episodes, decay, and consolidate."
  (:require [lemoria.consolidate :as consolidate]
            [lemoria.decay :as decay]
            [lemoria.utils :as u]))

(defn create-episode [prompt response config]
  {:id (str (java.util.UUID/randomUUID))
   :timestamp (u/now-iso)
   :prompt prompt
   :response response
   :weight (double (get-in config [:memory :initial-weight] 1.0))
   :memory-type :episodic})

(defn ingest-interaction [memory config prompt response]
  (let [episode (create-episode prompt response config)]
    (-> memory
        (update :episodic conj episode)
        (consolidate/consolidate-memory config))))

(defn apply-decay-only [memory config]
  (decay/apply-decay memory config (u/now-iso)))

(defn run-maintenance [memory config]
  (-> memory
      (apply-decay-only config)
      (consolidate/consolidate-memory config)))
