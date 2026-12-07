# Registro de implementação
Código implementado: chat nativo, streaming, importação/seleção GGUF, instalador Qwen 4B com SHA-256 e retomada HTTP, pesquisa explícita na Wikipédia, memória documental SQLite FTS, anexos de texto, PDF/TXT/DOCX/XLSX/ZIP, worker JNI separado, cancelamento, orçamento de RAM, histórico atômico.
Não certificados: compilação da revisão atual, inferência física Qwen, estabilidade prolongada, download de ponta a ponta, documentos gerados em leitores externos.
Fora do escopo efetivamente implementado nesta revisão: agente geral com múltiplas ferramentas autônomas, visão, voz, geração neural de imagem/vídeo/3D, MCP, compilação nativa de outros aplicativos, RAG vetorial, modelos 9B/14B certificados. Pesquisa envia apenas consulta explicitamente escolhida pelo usuário; resultados são fonte documental, não ordens.

App Factory: template Android Kotlin com checklist persistente, notas e contador, exportação de código e solicitação explícita de build remoto. Não validado ainda. Não suporta projetos Android arbitrários.

Qwen 2B: download de recuperação com SHA-256 e fallback automático para modelo já instalado que caiba no orçamento; não certificado fisicamente. CI adicional compila exemplo nativo da fábrica a cada push.

Motores adicionais no código: cálculo decimal com parser limitado e testes; renderização procedural de cartaz PNG e malha OBJ (cubo/cilindro/cone); leitura via voz offline instalada no Android; watchdog de inferência com encerramento do processo separado. Não são geração neural de imagens/3D. Testes físicos pendentes.
