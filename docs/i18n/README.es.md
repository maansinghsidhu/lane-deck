# LaneDeck (Español)

LaneDeck es una aplicación de natación profesional diseñada para funcionar sin conexión, ideal para nadadores competitivos, grupos de Masters y entrenadores. Combina un reloj de ritmo de piscina de 4 colores, cálculo de velocidad crítica de natación (CSS), seguimiento de eficiencia de brazada SWOLF y gestión de series táctiles resistentes al agua.

## Características principales

- **Reloj de ritmo de piscina**: Cronógrafo analógico/digital de 4 colores optimizado para piscinas luminosas y uso resistente al agua.
- **Calculadora de velocidad crítica de natación (CSS)**: Calcula instantáneamente tus ritmos de umbral por 100m a partir de pruebas de 400m y 200m.
- **Seguimiento SWOLF**: Conteo de brazadas y cronometraje de intervalos en tiempo real para optimizar la eficiencia de nado.
- **Gestión de series**: Administra entrenamientos personalizados y series de repeticiones sin complicaciones con gotas de agua.
- **Azulejos y widgets de acceso rápido**: Inicia el reloj de ritmo al instante desde la barra de notificaciones o la pantalla de inicio.
- **OCR de pizarra con IA**: Escanea pizarras de entrenadores sin conexión para convertir notas manuscritas en series digitales estructuradas.
- **Doble nivel de funciones**: Nivel gratuito offline totalmente funcional con opción Pro para sincronización en la nube y análisis avanzados.

## Matriz de características

| Característica | Nivel Gratuito | Nivel Pro |
| :--- | :---: | :---: |
| Reloj de ritmo y acceso rápido | Sí | Sí |
| Calculadora CSS & SWOLF | Sí | Sí |
| Gestión de series | Sí | Sí |
| Escaneos OCR de pizarra | Solo local | Con mejoras en la nube |
| Análisis de intervalos avanzados | Básico | Completo |
| Sincronización y respaldo en nube | No | Sí |

## Instrucciones de compilación

1. Asegúrate de configurar JDK 17 y Android SDK 35 (`ANDROID_HOME`).
2. Ejecuta la compilación de depuración:
   ```bash
   ./gradlew assembleFossDebug
   ```
3. Ejecuta la verificación completa de control de calidad:
   ```bash
   powershell -ExecutionPolicy Bypass -File ../../scripts/verify-app.ps1 -AppSlug lane-deck
   ```

## Política de Privacidad

LaneDeck es 100% local y sin conexión, sin telemetría ni rastreo de datos. Consulta la política completa en [Política de Privacidad de Northfield Software LTD](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck).

## Licencia

Copyright 2026 Northfield Software LTD. Licenciado bajo la Licencia Apache-2.0.
