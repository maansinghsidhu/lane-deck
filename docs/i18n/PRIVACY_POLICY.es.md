# Política de Privacidad — LaneDeck

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección registrada:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo electrónico de contacto:** maanindersinghsidhu@gmail.com  
**ID de paquete:** `com.northfield.lanedeck`

## 1. Arquitectura local y sin conexión
LaneDeck está diseñado para funcionar completamente sin conexión en el borde de la piscina, sin requerir una cuenta obligatoria. Las tablas de entrenamiento, los registros de pruebas de velocidad crítica de natación (CSS), los puntajes SWOLF y las preferencias de visualización se almacenan localmente en tu dispositivo mediante una base de datos Room SQLite cifrada en reposo y Jetpack DataStore. No recopilamos análisis, telemetría de comportamiento ni identificadores publicitarios de terceros.

## 2. Inicio de sesión opcional con Google y sincronización en la nube
Si decides iniciar sesión mediante Google Credential Manager en la pantalla de Pro y Sincronización:
- La autenticación utiliza el aislamiento de inquilinos de Google Identity Platform (`lane-deck-fw42h`).
- Tu identificador (UID) y correo electrónico se utilizan exclusivamente para aislar tus documentos privados dentro de nuestra base de datos Cloud Firestore denominada `lane-deck`, protegida por reglas de seguridad estrictas.
- Puedes cerrar sesión en cualquier momento; tus tablas locales seguirán estando accesibles sin conexión.

## 3. OCR opcional de pizarra del entrenador (Firebase AI Logic)
Cuando un usuario Pro pulsa **Importar a tabla** en una nota de pizarra o foto de entrenamiento adjunta, la imagen seleccionada y la indicación en abreviaturas se envían de forma cifrada (TLS) a Firebase AI Logic (`gemini-2.5-flash`) estrictamente para analizar y estructurar los bloques de entrenamiento de tu tabla. Las imágenes nunca se venden, utilizan para publicidad ni se escanean en segundo plano. Si no hay conexión o no está configurado, LaneDeck recurre a su analizador determinista en el dispositivo.

## 4. Facturación de Google Play
Las suscripciones (`lanedeck_pro_monthly`, `lanedeck_pro_yearly`) y las compras únicas de por vida (`lanedeck_pro_lifetime`) se procesan exclusivamente a través de Google Play Billing Library v8. Northfield Software LTD nunca recibe ni almacena los datos de tu tarjeta de pago.

## 5. Exportaciones y permisos
- `POST_NOTIFICATIONS` y `FOREGROUND_SERVICE_SPECIAL_USE`: se utilizan exclusivamente cuando inicias la notificación activa del temporizador de salida junto a la piscina.
- Las exportaciones en CSV, JSON y los PDF plastificados de entrenamiento se guardan en archivos locales accesibles o se muestran para su uso compartido explícito; las hojas de cálculo neutralizan los prefijos de fórmulas CSV para mayor seguridad.

## 6. Eliminación de datos y soporte
Para solicitar la eliminación de tablas sincronizadas en la nube o realizar consultas sobre privacidad, comunícate a `maanindersinghsidhu@gmail.com` o escribe a Northfield Software LTD, 89 Queens Head Road, Birmingham, Reino Unido.
