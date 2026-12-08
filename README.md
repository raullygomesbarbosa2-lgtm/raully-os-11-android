# RAULLY OS 11 — Launcher Android nativo

Projeto Android Studio em Kotlin para Moto G06 / Android 15. É um launcher/app, não troca o Android e não toca em bootloader, recovery, partições, root, SIM, contas ou arquivos pessoais. Não pede permissões de armazenamento ou de inicialização automática.

## O que contém
- Tela animada “Iniciando RAULLY OS 11”, fundo escuro/azul e barra visual de progresso.
- Área inicial nativa que lista aplicativos instalados e abre o escolhido.
- Botão para abrir as configurações de launcher padrão e trocar de volta para a interface original.
- Manifesto com categoria HOME: apenas oferece o app como launcher; o usuário escolhe o padrão no diálogo/tela do Android.

## Importante sobre a inicialização
O app não substitui a animação do bootloader. O Android inicia normalmente. O sistema usa o launcher escolhido quando abre a tela inicial, de acordo com as regras de inicialização e bloqueio do Android. O app não força abertura sobre a tela de bloqueio e não usa receiver para tentar contornar restrições em segundo plano.

## Compilar no Android Studio
1. Abra a pasta `raully-os-11` no Android Studio atualizado.
2. Aceite a sincronização do Gradle e instale Android SDK Platform 35 caso solicitado.
3. Escolha `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
4. APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

Requisitos do projeto: JDK 17, Android Gradle Plugin 8.7.3, Gradle 8.9, SDK 35. `minSdk 26` (Android 8.0+).

## Testar no aparelho
Instale o APK; abra RAULLY OS 11 e escolha-o como app de início quando o Android perguntar. Para reverter, use o botão “Escolher launcher padrão / voltar ao original” e selecione o launcher Motorola/Android. Também pode escolher em Configurações > Apps > Apps padrão > App de início. Instalar o APK sozinho não altera o launcher padrão.

## Estado do teste
O código é entregue para compilação e teste. Este ambiente não tem Android SDK/JDK local nem aparelho conectado; compilação remota e teste real no Moto G06 ainda precisam ser concluídos/confirmados. A barra representa a animação da experiência, não mede o progresso interno do boot Android.
