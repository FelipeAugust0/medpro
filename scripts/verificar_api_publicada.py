"""Verifica a API de avaliacao sem criar, atualizar ou excluir registros."""
import json
import time
import urllib.error
import urllib.request

BASE_URL = "https://medpro-api-bejf.onrender.com"


def requisitar(metodo, caminho, dados=None, token=None):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    request = urllib.request.Request(
        BASE_URL + caminho,
        data=None if dados is None else json.dumps(dados).encode(),
        headers=headers,
        method=metodo,
    )
    try:
        response = urllib.request.urlopen(request, timeout=65)
    except urllib.error.HTTPError as error:
        response = error
    with response:
        body = response.read().decode()
        return response.code, json.loads(body) if body else None


def verificar():
    codigo, corpo = requisitar("POST", "/login", {
        "login": "andre.roberto@medpro.com", "senha": "123456"
    })
    assert codigo == 200 and corpo.get("token"), ("login", codigo)
    token = corpo["token"]
    for recurso in ("medicos", "pacientes", "consultas"):
        codigo, corpo = requisitar("GET", "/" + recurso, token=token)
        assert codigo == 200 and isinstance(corpo.get("content"), list), (recurso, codigo)
        codigo, _ = requisitar("GET", "/" + recurso)
        assert codigo == 401, ("sem token", recurso, codigo)
    codigo, corpo = requisitar("POST", "/login", {
        "login": "andre.roberto@medpro.com", "senha": "errada"
    })
    assert codigo == 401 and corpo == {"mensagem": "Login ou senha inválidos"}
    codigo, corpo = requisitar("POST", "/login", {
        "login": "naoexiste-validacao@medpro.com", "senha": "errada"
    })
    assert codigo == 401 and corpo == {"mensagem": "Login ou senha inválidos"}
    codigo, corpo = requisitar("GET", "/consultas", token="token-invalido")
    assert codigo == 401 and corpo.get("mensagem") == "Token JWT inválido ou expirado!"
    for recurso in ("medicos", "pacientes", "consultas"):
        codigo, corpo = requisitar("GET", "/" + recurso + "/9223372036854775807", token=token)
        assert codigo == 404 and corpo is None, ("id inexistente", recurso, codigo)
        codigo, corpo = requisitar("POST", "/" + recurso, {}, token)
        assert codigo == 400 and isinstance(corpo, list) and corpo, ("campos", recurso, codigo)
        assert all("campo" in erro and "mensagem" in erro for erro in corpo)
    for recurso in ("medicos", "pacientes"):
        # A validacao acontece antes de buscar o id: este PUT sempre e rejeitado.
        codigo, corpo = requisitar("PUT", "/" + recurso, {
            "id": 9223372036854775807, "endereco": {"cep": "123"}
        }, token)
        assert codigo == 400 and isinstance(corpo, list), ("endereco parcial", recurso, codigo)
        assert any(erro.get("campo") == "endereco.cep" for erro in corpo)
    print("OK: login, JWT, listagens, 400, 401, 404 e validacao do PUT na API publicada.", flush=True)


if __name__ == "__main__":
    limite = time.monotonic() + 540
    tentativa = 0
    while True:
        tentativa += 1
        try:
            verificar()
            break
        except (AssertionError, urllib.error.URLError, TimeoutError, ValueError) as erro:
            if time.monotonic() >= limite:
                raise
            print(f"Tentativa {tentativa}: aguardando inicializacao/deploy ({type(erro).__name__}: {erro})", flush=True)
            time.sleep(20)
