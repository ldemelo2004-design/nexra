# NEXRA / INFINITY
Aplicativo Android nativo com IA local GGUF.
## Distribuição offline (v0.2.0)
**NEXRA Offline APK** em Actions cria duas edições com pesos reais dentro do APK: Qwen3.5 4B IQ2_M (1,95 GB de pesos, quantização mais agressiva) e Qwen3.5 2B Q4_K_M (1,31 GB de pesos). A IA é preparada automaticamente por cópia local com SHA-256 na primeira abertura; não há download obrigatório no aplicativo. Reserve pelo menos o tamanho dos pesos mais 2 GiB livres após instalar. O APK ocupa espaço adicional até a cópia ser concluída.
O pacote offline completo Qwen 4B Q4_K_M inclui APK e GGUF de 3,03 GB em um único download de Actions. Extraia e importe o GGUF localmente; não é um único APK porque a versão Q4 ultrapassa o limite conservador de 2 GB. 
Fontes: https://huggingface.co/bartowski/Qwen_Qwen3.5-4B-GGUF (IQ2_M), https://huggingface.co/gguf/Qwen3.5-2B-GGUF (2B Q4), https://huggingface.co/ggml-org/Qwen3.5-4B-GGUF (4B Q4); pesos Apache-2.0. A compilação verifica hash, assinatura APK e conteúdo empacotado. Não inclua os pesos no Git.
APK debug: chaves geradas pelo CI podem variar entre builds; não é release assinado para atualização persistente. Não desinstale uma versão com dados importantes sem exportá-los.
## Recursos
Chat local, streaming, seleção/importação GGUF, memória SQLite, pesquisa explícita Wikipédia, exportação TXT/PDF/DOCX/XLSX/ZIP, cálculo, cartaz PNG e OBJ procedurais, voz offline instalada no Android, App Factory de templates Kotlin com build remoto autorizado.
Não há garantia de desempenho físico. Veja docs/STATUS.md.

## Power v0.3.0
NEXRA Power Offline Models gera pacotes independentes APK + GGUF: Qwen3.5 9B IQ3_XXS 3,79 GB, Qwen3.5 9B IQ3_XXS 4,53 GB (quantização diferente), Qwen3 14B IQ2_M 5,32 GB experimental e Qwen3.5 4B Q4_K_M 3,03 GB. Extraia e importe localmente; não há download de pesos após instalar. Sem limite fixo de tamanho de importação: depende do armazenamento disponível. O carregamento depende da RAM real e usa contexto adaptativo. Não há comprovação de desempenho 9B/14B em telefone de 8 GB. Os APKs únicos menores continuam em NEXRA Offline APK; a assinatura agora usa chave de teste gerada explicitamente no runner (não estável entre builds).
