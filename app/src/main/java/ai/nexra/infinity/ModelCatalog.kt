package ai.nexra.infinity
object ModelCatalog {
    private val hashes=mapOf(
        "Qwen3.5-9B-IQ3_XXS.gguf" to "8c5edd788f4922013b9c26b5e49fc321b066fc9a8c407800a920f77873953f21",
        "Qwen_Qwen3.5-9B-IQ3_XXS.gguf" to "478d619ab6f27ca84c8e8650667329ba54bb5cecda5d732a19dc91c6fd6b6948",
        "Qwen_Qwen3-14B-IQ2_M.gguf" to "2c4d9143e2cd3827a1d4cf56da13e64918bdd664f8908ae4b6d86e55cf8d4bff",
        "Qwen3.5-4B-Q4_K_M.gguf" to "217002fa8008ef4fc6d548353a3aebef055a96e6ff8e0e2c0953ef8254a89c14"
    )
    fun expected(name:String)=hashes[name]
}
