(ns lemoria.similarity
  "Basic lexical overlap similarity for recurrence detection."
  (:require [lemoria.utils :as u]))

(defn token-set [text min-len]
  (set (u/tokenize text min-len)))

(defn overlap [a b]
  (let [i (clojure.set/intersection a b)
        d (max 1 (count (clojure.set/union a b)))]
    (/ (count i) d)))

(defn similarity-score [text-a text-b min-len]
  (overlap (token-set text-a min-len)
           (token-set text-b min-len)))

(defn recurrent-keywords
  "Returns frequent tokens across episodic memory, sorted by frequency."
  [episodes {:keys [token-min-length]} {:keys [min-token-frequency max-keywords]}]
  (->> episodes
       (mapcat #(u/tokenize (:prompt %) token-min-length))
       frequencies
       (filter (fn [[_ freq]] (>= freq min-token-frequency)))
       (sort-by val >)
       (take max-keywords)
       (map first)
       vec))
