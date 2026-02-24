(ns lemoria.core
  (:gen-class)
  (:require [clojure.string :as str]
            [lemoria.ai :as ai]
            [lemoria.cognition :as cog]
            [lemoria.export :as ex]
            [lemoria.memory :as mem]))

(defn- base-dir []
  (or (System/getenv "LEMORIA_HOME")
      (System/getProperty "user.dir")))

(defn- usage []
  (str "LemorIA CLI\n"
       "Usage:\n"
       "  clj -M:run ask \"texto\"\n"
       "  clj -M:run consolidate\n"
       "  clj -M:run decay\n"
       "  clj -M:run export\n"))

(defn- cmd-ask [prompt]
  (let [dir (base-dir)
        config (mem/load-config dir)
        memory (mem/load-memory dir)
        client (ai/build-client config)
        response (ai/ask! client prompt)
        updated (cog/ingest-interaction memory config prompt response)]
    (mem/save-memory! dir updated)
    (println response)))

(defn- cmd-consolidate []
  (let [dir (base-dir)
        config (mem/load-config dir)
        memory (mem/load-memory dir)
        updated (cog/run-maintenance memory config)]
    (mem/save-memory! dir updated)
    (println "Consolidation and decay completed.")))

(defn- cmd-decay []
  (let [dir (base-dir)
        config (mem/load-config dir)
        memory (mem/load-memory dir)
        decayed (cog/apply-decay-only memory config)]
    (mem/save-memory! dir decayed)
    (println "Decay pass completed.")))

(defn- cmd-export []
  (let [dir (base-dir)
        config (mem/load-config dir)
        memory (mem/load-memory dir)]
    (println (ex/export-context memory config))))

(defn -main [& args]
  (let [[command & more] args]
    (case command
      "ask" (if (seq more)
              (cmd-ask (str/join " " more))
              (println "Missing prompt text."))
      "consolidate" (cmd-consolidate)
      "decay" (cmd-decay)
      "export" (cmd-export)
      (println (usage)))))
