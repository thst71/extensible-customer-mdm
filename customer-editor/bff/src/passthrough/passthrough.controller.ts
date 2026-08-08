import { All, Controller, Req } from '@nestjs/common';
import { Request } from 'express';
import { ApiService } from '../api/api.service';

/**
 * Generic proxy: forwards every remaining {@code /api/*} call to the domain REST API,
 * preserving method, path, query and body. This is the single boundary the SPA talks to;
 * the global {@code PermissionGuard} (STUB) is applied here too.
 */
@Controller()
export class PassthroughController {
  constructor(private readonly api: ApiService) {}

  // Express 5 / path-to-regexp v8 requires a *named* wildcard (was "api/*").
  @All('api/*path')
  async proxy(@Req() req: Request) {
    const path = req.originalUrl; // e.g. /api/persons?customerId=...
    const body = req.body;
    switch (req.method) {
      case 'GET':
        return this.api.get(path, req);
      case 'POST':
        return this.api.post(path, body, req);
      case 'PUT':
        return this.api.put(path, body, req);
      case 'DELETE':
        return this.api.delete(path, req);
      default:
        return this.api.get(path, req);
    }
  }
}

