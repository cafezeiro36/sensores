package com.example.listadetarefas

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * SpeechHelper
 *
 * Encapsula o mecanismo de Text-to-Speech (TTS) usado para ler mensagens,
 * notificações, lembretes e alertas em voz alta.
 *
 * Esta é a funcionalidade central do aplicativo da empresa "Doma": fornecer
 * informações por áudio para auxiliar funcionários com necessidades especiais,
 * em especial pessoas com deficiência visual.
 */
class SpeechHelper(
    context: Context,
    private val onReady: (() -> Unit)? = null
) : TextToSpeech.OnInitListener {

    private val tts: TextToSpeech = TextToSpeech(context, this)
    private var inicializado: Boolean = false

    /**
     * Callback de inicialização do TextToSpeech.
     * Define o idioma para Português do Brasil quando disponível.
     */
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val resultado = tts.setLanguage(Locale("pt", "BR"))
            // Se o português não estiver disponível, recai para o padrão do sistema.
            if (resultado == TextToSpeech.LANG_MISSING_DATA ||
                resultado == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                tts.language = Locale.getDefault()
            }
            inicializado = true
            onReady?.invoke()
        }
    }

    /**
     * Lê o texto informado em voz alta.
     *
     * @param texto mensagem a ser falada.
     */
    fun falar(texto: String) {
        if (inicializado) {
            tts.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "id_lista_tarefas")
        }
    }

    /**
     * Libera os recursos do TextToSpeech.
     * Deve ser chamado no onDestroy da Activity.
     */
    fun liberar() {
        tts.stop()
        tts.shutdown()
    }
}
