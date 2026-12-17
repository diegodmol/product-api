import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "deve retornar os produtos ativos cuja descrição contém o texto, com saldo"

    request {
        method GET()
        urlPath("/api/v1/produtos") {
            queryParameters {
                parameter("descricao", "Descol")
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
        body([[
            idSequencial: 1,
            idProduto   : "1234567890123",
            descricao   : "Descol",
            precoCusto  : 10.5000,
            venda       : 19.9900,
            ativo       : "S",
            saldo       : 15,
            venda01     : 1,
            venda12     : 12
        ]])
    }
}
