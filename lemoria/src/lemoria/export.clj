(ns lemoria.export
  "Build compact reinjection context for any downstream LLM."
  (:require [clojure.string :as str]
            [lemoria.utils :as u]))

(defn- rank-by-weight [entries]
  (sort-by :weight > entries))

(defn- fmt-item [entry]
  (format "- (%.2f) %s" (double (:weight entry)) (or (:prompt entry) (:summary entry) (:response entry))))

(defn- active-projects [episodic limit]
  (->> episodic
       rank-by-weight
       (map :prompt)
       (filter #(re-find #"(?i)project|build|launch|cli|roadmap|arquitectura" %))
       (take limit)))

(defn export-context [memory config]
  (let [max-chars (get-in config [:memory :max-export-chars] 6000)
        id-summary (->> (:identity memory) rank-by-weight (take 6) (map fmt-item) (str/join "\n"))
        sem-top (->> (:semantic memory) rank-by-weight
                     (take (get-in config [:memory :top-semantic-limit] 8))
                     (map fmt-item)
                     (str/join "\n"))
        projects (->> (active-projects (:episodic memory) (get-in config [:memory :active-project-limit] 5))
                      (map #(str "- " %))
                      (str/join "\n"))
        raw (str "# LemorIA Cognitive Snapshot\n\n"
                 "## Identity\n" (if (str/blank? id-summary) "- no identity signals yet" id-summary) "\n\n"
                 "## Semantic Themes\n" (if (str/blank? sem-top) "- no semantic themes consolidated" sem-top) "\n\n"
                 "## Active Projects\n" (if (str/blank? projects) "- no active projects detected" projects) "\n")]
    (u/truncate raw max-chars)))
