# Trabalho Prático | DGT2816: Interação com Sensores e Wearables

Este diretório contém o projeto **ListaDeTarefas**, desenvolvido para Wear OS (Android nativo com Kotlin) para atender às especificações das Microatividades e do Trabalho Prático da disciplina **DGT2816**.

O aplicativo foi projetado para a empresa fictícia **Doma** com foco em acessibilidade para funcionários com necessidades especiais. Ele utiliza saídas de áudio, síntese de voz (Text-To-Speech) para leitura de alertas, monitoramento dinâmico de conexões de fones de ouvido e redirecionamento facilitado para as configurações do Bluetooth do sistema.

---

## 🛠️ Tecnologias Utilizadas
*   **Plataforma**: Android Wear OS (API 30+ - Android 11.0 R ou superior)
*   **Linguagem**: Kotlin (seguindo os padrões modernos recomendados pelo Android e Google)
*   **Build System**: Gradle 8.2

---

## 📂 Estrutura do Projeto e Mapeamento das Atividades

Aqui está como as tarefas e arquivos criados se relacionam com o roteiro da disciplina:

### 1. Configurações de Ambiente (Microatividades 1 e 4)
*   As instruções de instalação e configuração do Android Studio e do emulador estão cobertas no roteiro original da disciplina.
*   **Hardware Emulado Recomendado**: `Wear OS Small Round` (API 30).

### 2. Criação do Projeto e Permissões (Microatividades 2 e 3)
*   **Pasta e Namespace**: O projeto usa a estrutura padrão do pacote `com.example.listadetarefas` e o nome **ListaDeTarefas**.
*   **AndroidManifest.xml**:
    *   Registra a `MainActivity` com a intenção principal (`android.intent.action.MAIN`) e categoria launcher (`android.intent.category.LAUNCHER`) para ser exibido na gaveta de apps do relógio.
    *   Declara as permissões obrigatórias da prática:
        *   `android.permission.BODY_SENSORS`
        *   `android.permission.WAKE_LOCK`
        *   `android.permission.BLUETOOTH` / `android.permission.BLUETOOTH_CONNECT` (para gerenciar conexões de fone).

### 3. Interface de Usuário (Microatividade 3)
*   **`activity_main.xml`**: Layout otimizado para telas redondas usando `BoxInsetLayout`, contendo:
    *   **Título do App**: Identificando a solução como "Doma Acessível".
    *   **Indicador de Status**: Exibe qual saída de áudio está ativa no momento.
    *   **`ListView`**: Exibe uma lista de alertas críticos da empresa.
    *   **Botão de Ação**: Um botão estilizado com gradiente de alta qualidade para disparar a leitura do alerta.
*   **`list_item_task.xml`**: Cada item da lista é estilizado individualmente com uma estética premium estilo "glassmorphism" (fundo com transparência, borda sutil e cantos arredondados) para uma ótima visualização em dispositivos OLED/Wearable.

### 4. Lógica de Áudio e Acessibilidade (Trabalho Prático)
*   **`AudioHelper.kt`**:
    *   Encapsula o uso do `AudioManager` e do `PackageManager`.
    *   Fornece a função `audioOutputAvailable(type)` que verifica a presença do alto-falante (`TYPE_BUILTIN_SPEAKER`) ou fones de ouvido Bluetooth conectados (`TYPE_BLUETOOTH_A2DP`).
*   **`MainActivity.kt`**:
    *   **TextToSpeech (TTS)**: Inicializa o sintetizador de voz padrão em Português (`pt-BR`).
    *   **Detecção Dinâmica**: Registra um `AudioDeviceCallback` que monitora em tempo real a adição ou remoção de fones de ouvido Bluetooth, atualizando a interface dinamicamente (se um fone for plugado, o app muda o status para *Fone Bluetooth*; se removido, volta para *Alto-falante* ou *Sem Saída*).
    *   **Redirecionamento Bluetooth**: Caso o usuário tente ler uma mensagem e nenhuma saída de áudio esteja ativa, o app exibe um aviso e abre diretamente as configurações de pareamento de Bluetooth do Wear OS (`Settings.ACTION_BLUETOOTH_SETTINGS`) facilitando a experiência do funcionário.

---

## 🚀 Como Executar o Projeto

1.  Abra o **Android Studio**.
2.  Na tela de boas-vindas, selecione **Open** e navegue até a pasta deste projeto: `periodo-4/DGT2816-TrabalhoPratico`.
3.  O Android Studio irá carregar e indexar os arquivos Gradle. O arquivo `local.properties` já aponta para a pasta do SDK padrão do Windows (`AppData/Local/Android/Sdk`).
4.  Abra o **Device Manager** (Tools > Device Manager).
5.  Inicie um emulador Wear OS (API 30 de preferência).
6.  Clique no botão **Run** (ícone verde de Play) no topo para instalar e iniciar o aplicativo no emulador do relógio.

---

## 📸 Guia de Capturas para Entrega (PDF)

Conforme solicitado nas orientações de entrega, você deve documentar o funcionamento do app com capturas de tela. Sugere-se tirar as seguintes fotos/prints do emulador:
1.  **Tela Principal Inicial**: Mostrando a lista de tarefas da empresa Doma com o status "Alto-falante" ou "Sem Saída".
2.  **Item Selecionado**: Captura com o pop-up (Toast) ao tocar em uma tarefa da lista.
3.  **Abertura do Bluetooth**: Se possível, simule a ausência de áudio, clique no botão e tire print da tela de configurações de Bluetooth sendo aberta pelo app.
