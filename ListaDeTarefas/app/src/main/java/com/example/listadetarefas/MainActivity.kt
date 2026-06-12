package com.example.listadetarefas

import android.content.Intent
import android.media.AudioDeviceInfo
import android.os.Bundle
import android.provider.Settings
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.listadetarefas.databinding.ActivityMainBinding

/**
 * MainActivity
 *
 * Tela principal do aplicativo "Lista de Tarefas" para Wear OS.
 *
 * Reúne todos os requisitos das microatividades e do Trabalho Prático:
 *  - Interface com uma ListView (lista de tarefas) e um Button (Microatividade 3).
 *  - Detecção das saídas de áudio disponíveis (alto-falante / Bluetooth).
 *  - Leitura das tarefas em voz alta via Text-to-Speech (acessibilidade).
 *  - Detecção dinâmica de conexão/desconexão de fones Bluetooth.
 *  - Atalho para as configurações de Bluetooth quando nenhum fone está conectado.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var audioHelper: AudioHelper
    private lateinit var speechHelper: SpeechHelper

    // Lista de tarefas de exemplo exibida na ListView.
    private val tarefas = mutableListOf(
        "Reunião de equipe às 09h",
        "Responder e-mails importantes",
        "Tomar água",
        "Verificar alertas de segurança",
        "Pausa para alongamento"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializa os auxiliares de áudio e de voz.
        audioHelper = AudioHelper(this)
        speechHelper = SpeechHelper(this)

        configurarLista()
        configurarBotao()
        configurarDeteccaoDeAudio()
    }

    /**
     * Preenche a ListView com as tarefas e permite ler uma tarefa em voz alta
     * ao tocar em um item.
     */
    private fun configurarLista() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            tarefas
        )
        binding.listViewTarefas.adapter = adapter

        // Ao tocar em uma tarefa, o app a lê em voz alta.
        binding.listViewTarefas.setOnItemClickListener { _, _, posicao, _ ->
            val tarefa = tarefas[posicao]
            speechHelper.falar(tarefa)
        }
    }

    /**
     * Configura o botão que lê toda a lista de tarefas em voz alta,
     * verificando antes se há uma saída de áudio adequada.
     */
    private fun configurarBotao() {
        binding.botaoLerTarefas.setOnClickListener {
            val temAltoFalante = audioHelper.isSpeakerAvailable()
            val temBluetooth = audioHelper.isBluetoothHeadsetConnected()

            if (temAltoFalante || temBluetooth) {
                // Existe saída de áudio: lê todas as tarefas em sequência.
                val textoCompleto = "Suas tarefas de hoje são: " +
                    tarefas.joinToString(separator = ". ")
                speechHelper.falar(textoCompleto)
            } else {
                // Nenhuma saída disponível: orienta o usuário a conectar um fone.
                Toast.makeText(
                    this,
                    "Nenhuma saída de áudio disponível. Conecte um fone Bluetooth.",
                    Toast.LENGTH_LONG
                ).show()
                abrirConfiguracoesBluetooth()
            }
        }
    }

    /**
     * Registra o callback de detecção dinâmica de dispositivos de áudio,
     * avisando o usuário quando um fone Bluetooth é conectado ou desconectado.
     */
    private fun configurarDeteccaoDeAudio() {
        audioHelper.registerDeviceCallback(
            onBluetoothConnected = {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Fone Bluetooth conectado.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onBluetoothDisconnected = {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Fone Bluetooth desconectado.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    /**
     * Abre diretamente a tela de configurações de Bluetooth do sistema,
     * facilitando a conexão de um fone — conforme o passo 4 do Trabalho Prático.
     */
    private fun abrirConfiguracoesBluetooth() {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            putExtra("EXTRA_CONNECTION_ONLY", true)
            putExtra("EXTRA_CLOSE_ON_CONNECT", true)
            putExtra("android.bluetooth.devicepicker.extra.FILTER_TYPE", 1)
        }
        startActivity(intent)
    }

    override fun onDestroy() {
        // Libera os recursos para evitar vazamentos.
        audioHelper.unregisterDeviceCallback()
        speechHelper.liberar()
        super.onDestroy()
    }
}
