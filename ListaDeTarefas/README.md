# Lista de Tarefas — Aplicativo Wear OS

Aplicativo Wear OS desenvolvido para a empresa fictícia **"Doma"**, com o objetivo
de oferecer **assistência por áudio** a funcionários com necessidades especiais.
O app lê tarefas, mensagens e alertas em voz alta, detecta as saídas de áudio
disponíveis (alto-falante interno ou fone Bluetooth) e facilita a conexão de fones
quando necessário.

Projeto referente ao **Trabalho Prático — Lidando com sensores em dispositivos móveis**.

---

## Funcionalidades

- **Interface Wear OS** com uma `ListView` (lista de tarefas) e um `Button`, otimizada para telas redondas.
- **Leitura por voz (Text-to-Speech)** em Português do Brasil — toque em uma tarefa para ouvi-la, ou use o botão para ouvir a lista inteira.
- **Detecção de saídas de áudio** com `getDevices()` e `FEATURE_AUDIO_OUTPUT`:
  - `TYPE_BUILTIN_SPEAKER` (alto-falante integrado);
  - `TYPE_BLUETOOTH_A2DP` (fone Bluetooth conectado).
- **Detecção dinâmica** de conexão/desconexão de fones via `registerAudioDeviceCallback`.
- **Atalho para configurações de Bluetooth** (`ACTION_BLUETOOTH_SETTINGS`) quando nenhuma saída de áudio está disponível.

---

## Requisitos

- **Android Studio** (Hedgehog 2023.1.1 ou mais recente).
- **JDK 17** (já incluso no Android Studio).
- **Android SDK** com a **API 30 (Android 11.0 - R)** instalada.
- Um **emulador Wear OS** (ex.: *Wear OS Small Round, API 30*) ou um dispositivo Wear OS real.

---

## Como executar

1. Abra o **Android Studio**.
2. Selecione **File > Open** e escolha a pasta `ListaDeTarefas`.
3. Aguarde o Gradle sincronizar. *(Ao abrir o projeto, o Android Studio gera
   automaticamente o arquivo `gradle/wrapper/gradle-wrapper.jar`, caso ele ainda
   não exista.)*
4. Crie/inicie um emulador Wear OS pelo **Device Manager**
   (*Tools > Device Manager > Create Device > Wear OS*).
5. Clique em **Run ▶** para instalar e executar o app no emulador.

---

## Estrutura do projeto

```
ListaDeTarefas/
├── app/
│   ├── build.gradle.kts            # Dependências do módulo (Wear OS, AppCompat, etc.)
│   └── src/main/
│       ├── AndroidManifest.xml     # Permissões, intent-filter e config Wear OS
│       ├── java/com/example/listadetarefas/
│       │   ├── MainActivity.kt     # Tela principal (ListView + Button + áudio)
│       │   ├── AudioHelper.kt      # Detecção/enumeração de saídas de áudio
│       │   └── SpeechHelper.kt     # Leitura de mensagens em voz alta (TTS)
│       └── res/
│           ├── layout/activity_main.xml
│           ├── values/             # strings, cores e tema
│           └── mipmap-*/           # ícones do app
├── build.gradle.kts                # Build de nível superior
├── settings.gradle.kts
└── gradle/wrapper/                 # Gradle Wrapper
```

---

## Permissões utilizadas

| Permissão | Finalidade |
|-----------|-----------|
| `BODY_SENSORS` | Acesso a sensores corporais (requisito do roteiro). |
| `WAKE_LOCK` | Manter o dispositivo ativo durante a reprodução. |
| `BLUETOOTH` / `BLUETOOTH_CONNECT` | Conexão e uso de fones Bluetooth. |
| `MODIFY_AUDIO_SETTINGS` | Ajuste das configurações de áudio. |

---

## Observações sobre a pesquisa

O desenvolvimento e a pesquisa para este trabalho foram realizados de forma
**individual**, com apoio de **consulta a comunidades de desenvolvedores**
(documentação oficial do Android/Wear OS e fóruns técnicos) para a referência das
APIs de áudio.
