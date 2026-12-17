import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "deve retornar lista vazia quando nenhum produto corresponde à descrição"

    request {
        method GET()
        urlPath("/api/v1/produtos") {
            queryParameters {
                parameter("descricao", "XPTO")
            }
        }
        headers {
            header("X-API-Key", "test-api-key-0123456789abcdef0123456789")
        }
    }

    response {
        status OK()
        headers {
            contentType(applicationJson())
        }
        body([])
    }
}
