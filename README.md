# NEXRA / INFINITY
Aplicativo Android nativo, com identidade NEXRA e inferência local GGUF por llama.cpp. Alvo: ARM64, 8 GB RAM e 256 GB armazenamento.
## Instalação
O workflow Android Build gera um APK debug instalável quando a compilação passar. Abra Actions, selecione a execução bem-sucedida e baixe nexra-debug.
Importe um GGUF de instruções (preferencialmente Qwen3.5 4B Q4_K_M) pelo seletor de arquivos. Modelos não são incluídos no APK. O primeiro uso exige espaço para copiar o arquivo. Comece com 2048 tokens de contexto.
## Estado
Consulte docs/STATUS.md. Não há comprovação de funcionamento físico até os testes em aparelho. Não são prometidos 150 motores implementados.

Para gerar um pequeno conjunto de arquivos, comece a solicitação com /projeto. Se o modelo retornar JSON completo no formato files/path/content, use ZIP na resposta. Isso exporta código-fonte, não compila nem executa o código gerado. O modelo pode falhar ou truncar o JSON. Os caminhos do ZIP são validados antes da exportação.

Instalação Qwen 4B disponível no aplicativo. Download ~3,03 GB, hash fixo, pausa/retomada quando o servidor suporta Range. Use + para pesquisar Wikipédia, criar projetos/planilhas ou indexar documentos de texto. Exportações Office são simples (DOCX texto e XLSX TSV; sem fórmulas). Contexto inicial agora 4096, limite 1024 tokens por resposta. Não há compilação de apps gerados no aparelho nesta revisão.

App Factory: /android cria especificação para um aplicativo nativo de checklist, notas ou contador. Exporta projeto Kotlin/Gradle ou solicita compilação GitHub Actions mediante token autorizado. A especificação é pública neste repositório; não use conteúdo privado. O APK é disponibilizado no artifact generated-app somente após sucesso. Não é um compilador universal de código arbitrário, nem compilação local.

Qwen 2B (~1,31 GB) também disponível para memória reduzida. A escolha de fallback verifica memória real e usa um modelo já instalado. 

Ferramentas adicionais: /calcular (funciona sem modelo), /cartaz (PNG tipográfico procedural), /3d (malha geométrica OBJ). Ouvir usa somente voz Android identificada como offline. O watchdog encerra o processo de inferência se o cancelamento não for atendido.
