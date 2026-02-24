(ns lemoria.decay
  "Temporal decay over memory weights."
  (:require [lemoria.utils :as u]))

(defn decay-weight [weight days rate floor]
  (max floor (* weight (- 1.0 (* days rate)))))

(defn- identity-stable? [entry stable-flags]
  (contains? stable-flags (:identity-type entry)))

(defn apply-decay
  [{:keys [episodic semantic identity] :as memory} {:keys [decay identity]} now-ts]
  (if-not (:enabled decay)
    memory
    (let [rate (:rate-per-day decay)
          floor (:floor decay)
          apply-one (fn [entry]
                      (let [days (u/days-between (:timestamp entry) now-ts)]
                        (update entry :weight decay-weight days rate floor)))]
      {:episodic (mapv apply-one episodic)
       :semantic (mapv apply-one semantic)
       :identity (mapv (fn [entry]
                         (if (identity-stable? entry (:stable-flags identity))
                           entry
                           (apply-one entry)))
                       identity)})))
