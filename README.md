# ClienteApp

## Descripción General

**ClienteApp** es una aplicación de Android desarrollada en Java que sirve como una herramienta integral para la gestión de clientes y sus archivos asociados. La aplicación está diseñada para ser robusta, manejando la captura de datos, el envío de archivos, y el registro de errores de manera eficiente.

### Principales Funcionalidades

*   **Formulario de Registro de Clientes:**
    *   Permite registrar la información básica de un cliente (CI, Nombre Completo, Dirección, Teléfono).
    *   Incluye la captura de tres (3) imágenes desde la cámara del dispositivo.
    *   Los datos del cliente se envían en formato JSON y las imágenes como archivos `multipart/form-data` a un servidor remoto.

*   **Carga Múltiple de Archivos:**
    *   Un segundo formulario permite seleccionar múltiples archivos (documentos, imágenes, etc.) del almacenamiento del dispositivo.
    *   Los archivos seleccionados se comprimen automáticamente en un único archivo `.zip`.
    *   El archivo `.zip` resultante se envía al servidor junto con el CI del cliente, también mediante una petición `multipart/form-data`.

*   **Sistema de Auditoría y Logs (Room):**
    *   La aplicación cuenta con un sistema de registro de errores local que utiliza una base de datos **Room**.
    *   Todos los fallos inesperados (errores de red, respuestas no exitosas del servidor, etc.) se guardan en una tabla `logs_app`.
    *   Se ha implementado una pantalla ("Ver Logs Locales") para que el desarrollador pueda visualizar los errores registrados directamente en la aplicación.

*   **Sincronización Automática de Logs (WorkManager):**
    *   Se utiliza **WorkManager** para programar una tarea periódica que se ejecuta cada 5 minutos.
    *   Esta tarea se encarga de recolectar todos los logs guardados localmente y enviarlos a un servidor.
    *   Una vez que los logs son enviados con éxito, se eliminan de la base de datos local para mantenerla limpia.

*   **Manejo de Red (Retrofit):**
    *   Toda la comunicación con el servidor se gestiona a través de **Retrofit**.
    *   Se ha implementado un manejo de errores de red robusto, incluyendo la verificación proactiva de la conexión a internet y el manejo de `timeouts`.
