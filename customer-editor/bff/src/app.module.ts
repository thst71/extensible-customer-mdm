import { Module } from '@nestjs/common';
import { HttpModule } from '@nestjs/axios';
import { APP_GUARD } from '@nestjs/core';
import { ApiService } from './api/api.service';
import { PermissionGuard } from './security/permission.guard';
import { WorkspaceController } from './workspace/workspace.controller';
import { PassthroughController } from './passthrough/passthrough.controller';

@Module({
  imports: [
    HttpModule.register({
      // Use explicit 127.0.0.1 to avoid IPv4/IPv6 ambiguity on "localhost";
      // API defaults to 8081 to avoid clashing with other services on 8080.
      baseURL: process.env.API_BASE_URL ?? 'http://127.0.0.1:8081',
      timeout: 10000,
    }),
  ],
  controllers: [
    // Frontend-shaped aggregation endpoints first, generic proxy last.
    WorkspaceController,
    PassthroughController,
  ],
  providers: [
    ApiService,
    // PERMISSION-CHECK: a single global guard is the BFF-level enforcement point.
    { provide: APP_GUARD, useClass: PermissionGuard },
  ],
})
export class AppModule {}


