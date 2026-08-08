import { Controller, Get, Param, Req } from '@nestjs/common';
import { Request } from 'express';
import { ApiService } from '../api/api.service';

/**
 * Frontend-shaped aggregation (BFF pattern): one round-trip assembles everything the
 * "customer workspace" screen needs, instead of the SPA making N calls (R-01, R-02, R-04).
 */
@Controller('bff/workspace')
export class WorkspaceController {
  constructor(private readonly api: ApiService) {}

  @Get(':customerId')
  async workspace(@Param('customerId') customerId: string, @Req() req: Request) {
    const [customer, orgTree, persons, addresses] = await Promise.all([
      this.api.get(`/api/customers/${customerId}`, req),
      this.api.get(`/api/organizations?customerId=${customerId}&view=tree`, req),
      this.api.get(`/api/persons?customerId=${customerId}`, req),
      this.api.get(`/api/addresses?customerId=${customerId}`, req),
    ]);
    return { customer, orgTree, persons, addresses };
  }
}

