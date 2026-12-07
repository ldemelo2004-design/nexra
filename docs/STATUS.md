# Registro de implementação
Código implementado: chat nativo, streaming, importação/seleção GGUF, instalador Qwen 4B com SHA-256 e retomada HTTP, pesquisa explícita na Wikipédia, memória documental SQLite FTS, anexos de texto, PDF/TXT/DOCX/XLSX/ZIP, worker JNI separado, cancelamento, orçamento de RAM, histórico atômico.
Não certificados: compilação da revisão atual, inferência física Qwen, estabilidade prolongada, download de ponta a ponta, documentos gerados em leitores externos.
Fora do escopo efetivamente implementado nesta revisão: agente geral com múltiplas ferramentas autônomas, visão, voz, geração neural de imagem/vídeo/3D, MCP, compilação nativa de outros aplicativos, RAG vetorial, modelos 9B/14B certificados. Pesquisa envia apenas consulta explicitamente escolhida pelo usuário; resultados são fonte documental, não ordens.

App Factory: template Android Kotlin com checklist persistente, notas e contador, exportação de código e solicitação explícita de build remoto. Não validado ainda. Não suporta projetos Android arbitrários.

Qwen 2B: download de recuperação com SHA-256 e fallback automático para modelo já instalado que caiba no orçamento; não certificado fisicamente. CI adicional compila exemplo nativo da fábrica a cada push.

Motores adicionais no código: cálculo decimal com parser limitado e testes; renderização procedural de cartaz PNG e malha OBJ (cubo/cilindro/cone); leitura via voz offline instalada no Android; watchdog de inferência com encerramento do processo separado. Não são geração neural de imagens/3D. Testes físicos pendentes.

Distribuição offline v0.2.0: código de extração automática do modelo assinado no APK, empacotamento e verificação SHA-256 no CI. Qwen 4B IQ2_M / 2B Q4_K_M em APKs separados; Qwen 4B Q4_K_M como pacote completo APK+GGUF. Nenhuma inferência precisa baixar modelo dentro do app nessas distribuições. A validação física da instalação e dos modelos continua necessária. A revisão 8b04a6d passou no Android Build e no smoke test Qwen 4B JNI em Linux.

Correção v0.3.0: falha do workflow 47869398290 identificada como debug.keystore ausente. Chave de desenvolvimento criada explicitamente antes de assinar. Pacotes de maior capacidade independentes do empacotamento APK único, sem teto de importação de 5 GiB. Testes de orçamento adaptativo adicionados. Modelos 9B e 14B aguardam validação de execução real no telefone.