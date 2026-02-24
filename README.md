# LemorIA

Repositorio de **LemorIA**, una infraestructura cognitiva personal para continuidad mental entre sesiones con LLMs.

## Estructura del proyecto

- `lemoria/`: implementación principal en Clojure CLI.
- `lemoria/resources/`: configuración y memorias persistidas en EDN.
- `lemoria/src/lemoria/`: módulos de lógica cognitiva y CLI.

## Cómo usar

1. Entrar al proyecto:
   ```bash
   cd lemoria
   ```
2. (Opcional) Configurar credenciales del proveedor LLM:
   ```bash
   export OPENAI_API_KEY="tu_api_key"
   ```
3. Ejecutar comandos del CLI:
   ```bash
   clj -M:run ask "Diseña una estrategia para mi proyecto"
   clj -M:run consolidate
   clj -M:run decay
   clj -M:run export
   ```

Documentación completa: [`lemoria/README.md`](lemoria/README.md).
