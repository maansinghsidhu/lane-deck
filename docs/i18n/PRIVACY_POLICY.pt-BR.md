# Política de Privacidade — LaneDeck

**Data de vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço registrado:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de contato:** maanindersinghsidhu@gmail.com  
**ID do pacote:** `com.northfield.lanedeck`

## 1. Arquitetura local e offline
O LaneDeck foi desenvolvido para funcionar inteiramente offline à beira da piscina, sem exigir a criação de uma conta obrigatória. Séries de treino, registros de testes de Velocidade Crítica de Nado (CSS), pontuações SWOLF e preferências de exibição são armazenados localmente no seu dispositivo em um banco de dados Room SQLite criptografado em repouso e no Jetpack DataStore. Nós não coletamos análises, telemetria comportamental ou identificadores de publicidade de terceiros.

## 2. Login opcional com Google e sincronização na nuvem
Se você optar por entrar usando o Google Credential Manager na tela Pro e Sincronização:
- A autenticação utiliza o isolamento de locatários da Google Identity Platform (`lane-deck-fw42h`).
- Seu identificador (UID) e e-mail são utilizados exclusivamente para isolar seus documentos privados dentro do nosso banco de dados Cloud Firestore denominado `lane-deck`, protegido por regras de segurança restritas.
- Você pode sair da conta a qualquer momento; suas séries locais continuam acessíveis offline.

## 3. OCR opcional de quadro do treinador (Firebase AI Logic)
Quando um usuário Pro toca em **Importar para série** em uma nota de quadro ou foto de treino anexada, a imagem selecionada e as instruções abreviadas são enviadas de forma criptografada (TLS) para o Firebase AI Logic (`gemini-2.5-flash`) estritamente para analisar e estruturar os blocos de treino da sua série. As imagens nunca são vendidas, usadas para publicidade ou escaneadas em segundo plano. Se estiver offline ou sem configuração, o LaneDeck utiliza seu analisador determinístico local no dispositivo.

## 4. Faturamento do Google Play
Assinaturas (`lanedeck_pro_monthly`, `lanedeck_pro_yearly`) e compras vitalícias (`lanedeck_pro_lifetime`) são processadas exclusivamente pela Google Play Billing Library v8. A Northfield Software LTD nunca recebe ou armazena os dados do seu cartão de pagamento.

## 5. Exportações e permissões
- `POST_NOTIFICATIONS` e `FOREGROUND_SERVICE_SPECIAL_USE`: utilizados exclusivamente quando você inicia a notificação ativa do cronômetro de saída à beira da piscina.
- Exportações em CSV, JSON e os PDFs plastificados de treino são salvos em arquivos locais acessíveis ou exibidos para compartilhamento explícito; as planilhas neutralizam prefixos de fórmulas em CSV por segurança.

## 6. Exclusão de dados e suporte
Para solicitar a exclusão de séries sincronizadas na nuvem ou tirar dúvidas sobre privacidade, entre em contato pelo e-mail `maanindersinghsidhu@gmail.com` ou escreva para Northfield Software LTD, 89 Queens Head Road, Birmingham, Reino Unido.
