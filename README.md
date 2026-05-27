# LDDM_AT2 Inventário simples

Aplicação Full Stack simples com:

- Backend Ktor (`server/`):
	- `GET /items` -> lista itens em JSON
	- `POST /items` -> cadastra novo item em JSON
	- Armazenamento em memória (lista local)
- App Android (Jetpack Compose em `composeApp/`):
	- Lista itens consumindo `GET /items`
	- Formulário para inserir consumindo `POST /items`
	- Feedback visual (mensagem + atualização da lista)

## Como rodar

### 1) Backend (Ktor)

No terminal, na raiz do projeto:

`./gradlew :server:run`

Servidor sobe em `http://localhost:8080`.

### 2) Android (Jetpack Compose)

- Execute o app pelo Android Studio/Gradle (`composeApp`).
- No Android Emulator, o app usa `http://10.0.2.2:8080` para acessar o backend rodando na sua máquina.

Se estiver em um celular físico:

- Troque `ANDROID_SERVER_BASE_URL` em `composeApp/src/androidMain/kotlin/com/fatec/at2_base/ServerConfig.kt` para o IP do seu PC na mesma rede, ex: `http://192.168.0.50:8080`.
- Garanta que PC e celular estão no mesmo Wi‑Fi.
- Se não conectar, libere a porta 8080 no Firewall do Windows.
- Teste no navegador do celular: `http://SEU_IP_DO_PC:8080/items` (deve retornar JSON).
