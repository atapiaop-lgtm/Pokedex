package com.example.pokedex

import com.example.pokedex.model.PokemonDao
import com.example.pokedex.network.PokemonApiService
import com.example.pokedex.repository.PokemonRepository
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

class PokemonRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var api: PokemonApiService
    private lateinit var dao: PokemonDao
    private lateinit var repository: PokemonRepository

    @Before
    fun setup() {

        mockWebServer = MockWebServer()
        mockWebServer.start()

        api = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokemonApiService::class.java)

        dao = mock(PokemonDao::class.java)

        repository = PokemonRepository(api, dao)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `getPokemonById devuelve datos correctamente`() =runBlocking {

        val mockJson = """
            {
              "name": "pikachu",
              "height": 4,
              "weight": 60,
              "sprites": {
                "front_default": "url_imagen"
              }
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(mockJson)
        )

        val result = repository.getPokemonById(25)

        assertNotNull(result)
        assertEquals("pikachu", result?.name)
        assertEquals(4, result?.height)
        assertEquals(60, result?.weight)
    }
    @Test
    fun `getPokemonById guarda en la base de datos`() = runBlocking {

        val mockJson = """
        {
          "name": "pikachu",
          "height": 4,
          "weight": 60,
          "sprites": {
            "front_default": "url_imagen"
          }
        }
    """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(mockJson)
        )

        val result = repository.getPokemonById(25)

        verify(dao).insertPokemon(result!!)
    }

    @Test
    fun `getPokemonById retorna null cuando API responde 404`() = runBlocking {

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(404)
        )

        val result = repository.getPokemonById(999)

        assertNull(result)

        verify(dao, never()).insertPokemon(any())
    }

    @Test
    fun `getPokemonById retorna null cuando hay falla de red`() = runBlocking {

        mockWebServer.enqueue(
            MockResponse()
                .setSocketPolicy(
                    okhttp3.mockwebserver.SocketPolicy.DISCONNECT_AT_START
                )
        )

        val result = repository.getPokemonById(25)

        assertNull(result)

        verify(dao, never()).insertPokemon(any())
    }
}