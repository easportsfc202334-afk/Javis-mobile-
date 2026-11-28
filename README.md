# Jarvis Mobile — projeto Android

Projeto inicial Android nativo, em Kotlin, com:
- Interface de conversa escura.
- Entrada de texto.
- Reconhecimento de fala em português (solicita modo offline ao serviço Android).
- Resposta por voz usando TextToSpeech do Android.
- Prefixo obrigatório “Senhor” nas respostas da Jarvis.
- Histórico local e uma anotação persistente.
- Sem permissão INTERNET: o app não envia conversas para servidores.

## Limitação importante
Esta entrega é um protótipo funcional de interface/voz/memória simples. **Ainda não contém um LLM local** e, portanto, não tem a capacidade de raciocínio, pesquisa profunda, agentes e ferramentas do OpenJarvis. O reconhecimento de fala offline depende do pacote de voz instalado no Android; `EXTRA_PREFER_OFFLINE` é uma preferência, não uma garantia. A voz TTS também depende dos dados de voz instalados.

## Compatibilidade
- Android 8.0 (API 26) ou superior.
- Android Studio recente.
- JDK 17.
- SDK Android 35.

## Como gerar o APK
1. Extraia o ZIP.
2. Abra a pasta `JarvisMobile` no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Selecione **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. O APK de depuração ficará em `app/build/outputs/apk/debug/app-debug.apk`.

## Sobre IA totalmente local
Para aproximar a capacidade do OpenJarvis, o próximo passo é integrar um runtime Android de inferência local (por exemplo, llama.cpp ou MediaPipe GenAI) e um modelo quantizado compatível com a RAM/CPU do aparelho. O arquivo do modelo é separado do APK e pode ocupar vários GB. Não incluí um modelo fictício nem uma dependência de nuvem escondida.

## Personalização
- Nome do app: `app/src/main/AndroidManifest.xml`
- Respostas locais: `LocalBrain.reply()` em `MainActivity.kt`
- Prefixo falado: `answer()` em `MainActivity.kt`
- Idioma e velocidade da voz: `onInit()` em `MainActivity.kt`

## Licença
Este protótipo é uma implementação independente. Consulte a licença Apache-2.0 do repositório OpenJarvis antes de reutilizar código original dele.
