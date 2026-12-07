# NEXRA / INFINITY
Aplicativo Android nativo, com identidade NEXRA e inferência local GGUF por llama.cpp. Alvo: ARM64, 8 GB RAM e 256 GB armazenamento.
## Instalação
O workflow Android Build gera um APK debug instalável quando a compilação passar. Abra Actions, selecione a execução bem-sucedida e baixe nexra-debug.
Importe um GGUF de instruções (preferencialmente Qwen3.5 4B Q4_K_M) pelo seletor de arquivos. Modelos não são incluídos no APK. O primeiro uso exige espaço para copiar o arquivo. Comece com 2048 tokens de contexto.
## Estado
Consulte docs/STATUS.md. Não há comprovação de funcionamento físico até os testes em aparelho. Não são prometidos 150 motores implementados.

Para gerar um pequeno conjunto de arquivos, comece a solicitação com /projeto. Se o modelo retornar JSON completo no formato files/path/content, use ZIP na resposta. Isso exporta código-fonte, não compila nem executa o código gerado. O modelo pode falhar ou truncar o JSON. Os caminhos do ZIP são validados antes da exportação.
