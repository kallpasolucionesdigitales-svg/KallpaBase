package com.kallpa.base.data

import com.kallpa.base.domain.Client

interface ClientRepository {
    suspend fun list(): List<Client>
    suspend fun get(id: String): Client?
    suspend fun save(client: Client)
    suspend fun delete(id: String)
}

/** Valor por defecto para pantallas que solo necesitan el repositorio de clientes en tests. */
object EmptyClientRepository : ClientRepository {
    override suspend fun list(): List<Client> = emptyList()
    override suspend fun get(id: String): Client? = null
    override suspend fun save(client: Client) = Unit
    override suspend fun delete(id: String) = Unit
}
