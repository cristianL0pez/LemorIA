(ns lemoria.consolidate
  "Consolidation rules: recurrence boosts and promotions to semantic/identity stores."
  (:require [lemoria.similarity :as sim]
            [lemoria.utils :as u]))

(defn- episode-text [{:keys [prompt response]}]
  (str prompt " " response))

(defn- recurrence-boost [episode recurrent-keywords boost token-min-length]
  (let [tokens (set (u/tokenize (episode-text episode) token-min-length))
        repeated? (some tokens recurrent-keywords)]
    (if repeated?
      (update episode :weight + boost)
      episode)))

(defn- upsert-promoted [coll promoted source-id target-type]
  (if (some #(= source-id (:source-id %)) coll)
    coll
    (conj coll (-> promoted
                   (assoc :source-id source-id)
                   (assoc :memory-type target-type)))))

(defn- promote-entry [memory entry thresholds]
  (let [w (:weight entry)
        source-id (:id entry)
        semantic? (>= w (:semantic thresholds))
        identity? (>= w (:identity thresholds))
        semantic' (if semantic?
                    (upsert-promoted (:semantic memory) entry source-id :semantic)
                    (:semantic memory))
        identity' (if identity?
                    (upsert-promoted (:identity memory)
                                     (assoc entry :identity-type (or (:identity-type entry) :candidate))
                                     source-id
                                     :identity)
                    (:identity memory))]
    (assoc memory :semantic semantic' :identity identity')))

(defn consolidate-memory [memory config]
  (let [episodes (:episodic memory)
        recurrent (sim/recurrent-keywords episodes (:memory config) (:consolidation config))
        boosted (mapv #(recurrence-boost % recurrent
                                         (get-in config [:consolidation :repetition-boost])
                                         (get-in config [:memory :token-min-length]))
                      episodes)]
    (reduce (fn [acc entry]
              (-> acc
                  (update :episodic conj entry)
                  (promote-entry entry (:thresholds config))))
            (assoc memory :episodic [])
            boosted)))
