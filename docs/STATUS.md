# Registro de implementação
| Componente | Estado |
|---|---|
| Identidade, chat Compose, histórico local, importação GGUF | Implementado no código; build e teste físico pendentes |
| llama.cpp / JNI, worker separado, limite conservador de memória e cancelamento | Implementado no código; build e teste físico pendentes |
| Streaming de tokens, seleção de modelos já importados e exportação ZIP estruturada | Implementado no código; teste pendente |
| Exportação de resposta TXT e PDF | Implementado no código; teste pendente |
| CI Android | Configurado; resultado depende da execução |
| Modelos 9B/14B | Experimentais, não certificados |
| Orquestração autônoma, ferramentas MCP, busca, RAG, compilação Android dentro do app | Não implementados |
| Geração de imagens, vídeo, música, 3D e demais motores | Não implementados |
| Testes prolongados e perfil térmico no Redmi Note 13 | Pendentes de aparelho físico |
Nenhum modelo é distribuído no APK. Não há inferência remota nem telemetria. O usuário escolhe seus pesos. Importação com validação de assinatura GGUF, sem verificação de origem/manifesto criptográfico nesta etapa. Processo separado reduz impacto de falhas mas não é uma sandbox de código arbitrário.
