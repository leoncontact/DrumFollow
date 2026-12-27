DRUM FOLLOW PLAYER — PROJETO ANDROID INICIAL

Protótipo Android nativo com:
• Seleção de arquivo de áudio pelo Android (MP3/WAV compatíveis)
• Play/pause
• Detecção experimental de pulsos no microfone e estimativa de BPM
• Ajuste de velocidade de playback usando BPM estimado

LIMITAÇÕES IMPORTANTES:
A detecção é baseada em picos de volume e pode contar pratos, caixa, ruído ou outros sons. Não é detecção musical profissional. O ajuste compara o BPM detectado com uma referência fixa de 100 BPM e muda também a altura/tom; não faz time-stretch avançado. O código ainda precisa ser compilado e testado em aparelho real.

Para compilar, abra o projeto em AndroidIDE ou Android Studio e execute assembleDebug. O APK debug normalmente sai em app/build/outputs/apk/debug/app-debug.apk.
