(ns lemoria.memory
  "I/O boundary for EDN persistence. Keeps filesystem concerns out of cognition modules."
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]))

(defn- read-edn-file [path fallback]
  (let [f (io/file path)]
    (if (.exists f)
      (with-open [r (java.io.PushbackReader. (io/reader f))]
        (edn/read r))
      fallback)))

(defn- write-edn-file! [path value]
  (spit path (pr-str value))
  value)

(defn load-config [base-dir]
  (read-edn-file (str base-dir "/resources/config.edn") {}))

(defn load-memory [base-dir]
  {:episodic (read-edn-file (str base-dir "/resources/episodic.edn") [])
   :semantic (read-edn-file (str base-dir "/resources/semantic.edn") [])
   :identity (read-edn-file (str base-dir "/resources/identity.edn") [])})

(defn save-memory! [base-dir {:keys [episodic semantic identity]}]
  (write-edn-file! (str base-dir "/resources/episodic.edn") episodic)
  (write-edn-file! (str base-dir "/resources/semantic.edn") semantic)
  (write-edn-file! (str base-dir "/resources/identity.edn") identity)
  {:episodic episodic :semantic semantic :identity identity})
