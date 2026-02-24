# LemorIA

**LemorIA** es una infraestructura cognitiva personal orientada a continuidad mental entre sesiones con LLMs.
No es un gestor de notas: es una arquitectura funcional de memoria y consolidación con separación explícita de capas.

---

## Visión

LemorIA implementa un **Segundo Cerebro Cognitivo Personal** en Clojure CLI con cuatro objetivos:

1. Capturar interacción (episodios) con trazabilidad.
2. Consolidar recurrencia hacia memoria semántica e identidad.
3. Aplicar degradación temporal de relevancia (decay).
4. Exportar un contexto comprimido, portable y reinyectable en cualquier LLM.

---

## Modelo cognitivo

### 1) Memoria episódica
- Registro crudo de interacción `{prompt, response}`.
- Cada episodio incluye UUID, timestamp UTC y weight inicial configurable.

### 2) Memoria semántica
- Hechos o temas recurrentes promovidos automáticamente cuando superan umbral semántico.

### 3) Memoria de identidad
- Rasgos persistentes de operación personal.
- Puede marcarse como estable para evitar decay agresivo.

### 4) Consolidación
- Detecta recurrencia por frecuencia de tokens clave.
- Incrementa weight por repetición temática.
- Promueve sin duplicar, preservando `:source-id` de origen episódico.

---

## Instalación

```bash
cd lemoria
clj -M:run export
```

Dependencias:
- Clojure CLI
- Variable `OPENAI_API_KEY` (o variable custom definida en `config.edn`)

---

## Uso CLI

### Preguntar al LLM + almacenar episodio
```bash
clj -M:run ask "Diseña una estrategia para mi proyecto"
```

### Ejecutar mantenimiento cognitivo (consolidación + decay)
```bash
clj -M:run consolidate
```

### Ejecutar decay explícito
```bash
clj -M:run decay
```

### Exportar snapshot cognitivo comprimido
```bash
clj -M:run export
```

---

## Arquitectura interna

```
lemoria/
├── deps.edn
├── README.md
├── resources/
│   ├── episodic.edn
│   ├── semantic.edn
│   ├── identity.edn
│   └── config.edn
└── src/lemoria/
    ├── core.clj
    ├── memory.clj
    ├── consolidate.clj
    ├── cognition.clj
    ├── ai.clj
    ├── export.clj
    ├── decay.clj
    ├── similarity.clj
    └── utils.clj
```

### Capas

- **IO (`memory.clj`)**: lectura/escritura EDN.
- **Lógica cognitiva pura (`cognition.clj`, `consolidate.clj`, `decay.clj`, `similarity.clj`, `export.clj`)**.
- **Proveedor LLM (`ai.clj`)**: interfaz desacoplada por protocolo.
- **CLI (`core.clj`)**: orquestación de comandos sin hardcodear reglas cognitivas.

---

## Configuración (`resources/config.edn`)

Parámetros clave:
- `:thresholds` → promoción semántica / identidad.
- `:decay` → tasa por día, mínimo y activación.
- `:llm` → provider, model, endpoint y variable de API key.
- `:memory` → weight inicial y límites de export.
- `:consolidation` → boost por recurrencia.

---

## Filosofía de diseño

- Inmutabilidad por defecto.
- Funciones puras para el núcleo cognitivo.
- Persistencia mínima y portable en EDN.
- Arquitectura extensible a embeddings, grafos semánticos y planificación cognitiva de largo plazo.

---

## Roadmap

1. Multi-proveedor (`:anthropic`, `:local-ollama`, etc).
2. Similaridad híbrida (léxica + embedding local opcional).
3. Política de consolidación jerárquica por dominios.
4. Índice semántico incremental.
5. Modo daemon con ciclo de mantenimiento automático.
