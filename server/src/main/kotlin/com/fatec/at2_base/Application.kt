package com.fatec.at2_base

import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json(
            Json {
                prettyPrint = true
                ignoreUnknownKeys = true
                isLenient = true
            },
        )
    }

    routing {
        get("/") { call.respondText("Ktor: ${Greeting().greet()}") }

        route("/items") {
            get {
                application.log.info("GET /items")
                call.respond(InventoryStore.list())
            }

            post {
                val request = try {
                    call.receive<CreateInventoryItemRequest>()
                } catch (e: io.ktor.server.plugins.ContentTransformationException) {
                    application.log.warn("POST /items com body inválido ou Content-Type incorreto")
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf(
                            "error" to "Body inválido. Envie JSON com Content-Type: application/json",
                        ),
                    )
                    return@post
                }

                application.log.info("POST /items (name='${request.name}', quantity=${request.quantity})")
                val trimmedName = request.name.trim()
                if (trimmedName.isBlank()) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "name não pode ser vazio"))
                    return@post
                }
                if (request.quantity < 0) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "quantity não pode ser negativo"))
                    return@post
                }
                val created = InventoryStore.add(trimmedName, request.quantity)
                call.respond(HttpStatusCode.Created, created)
            }
        }
    }
}

private object InventoryStore {
    private val nextId = AtomicInteger(1)
    private val items = CopyOnWriteArrayList<InventoryItem>()

    init {
        add("Caderno", 3)
        add("Caneta", 10)
    }

    fun list(): List<InventoryItem> = items.toList()

    fun add(name: String, quantity: Int): InventoryItem {
        val item = InventoryItem(
            id = nextId.getAndIncrement(),
            name = name,
            quantity = quantity,
        )
        items.add(item)
        return item
    }
}