# LaneDeck (Português do Brasil)

LaneDeck é um aplicativo de natação profissional voltado para funcionamento offline, projetado para nadadores competitivos, equipes Masters e treinadores. Ele combina um relógio de ritmo de 4 cores à beira da piscina, cálculo de Velocidade Crítica de Nado (CSS), rastreamento de eficiência de braçada SWOLF e gerenciamento de séries táteis resistentes à água.

## Recursos principais

- **Relógio de ritmo de piscina**: Cronômetro analógico e digital de 4 cores otimizado para piscinas iluminadas e uso com água.
- **Calculadora de Velocidade Crítica de Nado (CSS)**: Calcula instantaneamente o ritmo de limiar por 100m a partir de testes de 400m e 200m.
- **Rastreador SWOLF**: Contagem de braçadas e cronometragem de intervalos em tempo real para otimização do nado.
- **Gerenciamento de séries**: Gerencie treinos personalizados e séries de repetições perfeitamente, sem se preocupar com respingos d'água.
- **Atalhos e widgets**: Inicie o relógio de ritmo instantaneamente a partir da gaveta de notificações ou tela inicial.
- **OCR de quadro com IA**: Escaneie quadros de avisos de treinadores offline para converter anotações manuscritas em séries digitais estruturadas.
- **Dois níveis de recursos**: Versão gratuita offline totalmente funcional com opção Pro para sincronização em nuvem e análises avançadas.

## Matriz de recursos

| Recurso | Versão Gratuita | Versão Pro |
| :--- | :---: | :---: |
| Relógio de ritmo e atalhos | Sim | Sim |
| Calculadora CSS & SWOLF | Sim | Sim |
| Gerenciamento de séries | Sim | Sim |
| Escaneamento OCR de quadro | Apenas local | Aprimorado na nuvem |
| Análise avançada de intervalos | Básica | Completa |
| Sincronização e backup na nuvem | Não | Sim |

## Instruções de compilação

1. Certifique-se de configurar o JDK 17 e o Android SDK 35 (`ANDROID_HOME`).
2. Execute a compilação de depuração:
   ```bash
   ./gradlew assembleFossDebug
   ```
3. Execute a verificação completa de controle de qualidade:
   ```bash
   powershell -ExecutionPolicy Bypass -File ../../scripts/verify-app.ps1 -AppSlug lane-deck
   ```

## Política de Privacidade

O LaneDeck é 100% focado no funcionamento offline e local, sem telemetria ou rastreamento de dados. Leia a política completa em [Política de Privacidade da Northfield Software LTD](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck).

## Licença

Copyright 2026 Northfield Software LTD. Licenciado sob a Licença Apache-2.0.
