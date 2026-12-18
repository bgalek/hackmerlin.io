# hackmerlin.io

## Project Structure

- **backend**: Contains the Spring Boot application.
- **frontend**: Contains the React application.

## Getting Started

This project uses [OpenRouter](https://openrouter.ai/) (with free models by default) as the LLM backend.
To run the app, set the `OPENROUTER_API_KEY` environment variable or configure the following `application.yml` properties:

```yaml
merlin:
  openrouter:
    key: your-openrouter-api-key
    url: https://openrouter.ai/api/v1
    models:
      small: nvidia/nemotron-3.5-lightning:free
      smart: nvidia/nemotron-3.5-super-vl:free
```

## Running the Application

Start the application:

```sh
./gradlew run
```

and visit `http://localhost:8080`
