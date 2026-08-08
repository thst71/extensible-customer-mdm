import 'reflect-metadata';
import { NestFactory } from '@nestjs/core';
import { AppModule } from './app.module';

async function bootstrap() {
  const app = await NestFactory.create(AppModule);
  // The SPA is served from a different origin during development.
  app.enableCors({ origin: process.env.WEB_ORIGIN ?? 'http://localhost:4200', credentials: true });
  // The BFF is the single origin the SPA talks to; the Vite dev-proxy targets :3000.
  const port = process.env.BFF_PORT ?? 3000;
  await app.listen(port);
  // eslint-disable-next-line no-console
  console.log(`BFF listening on :${port}`);
}
bootstrap();

