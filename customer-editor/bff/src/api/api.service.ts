import { HttpService } from '@nestjs/axios';
import { Injectable } from '@nestjs/common';
import { Request } from 'express';
import { firstValueFrom } from 'rxjs';
import { AxiosRequestConfig } from 'axios';

/**
 * Thin typed client to the domain REST API. Forwards the acting steward (X-Actor) for audit
 * stamping. Authentication of that actor is a BFF concern (stubbed in this iteration).
 */
@Injectable()
export class ApiService {
  constructor(private readonly http: HttpService) {}

  private config(req?: Request): AxiosRequestConfig {
    // PERMISSION-CHECK: in a real BFF the actor comes from the authenticated session,
    // not from a client-supplied header.
    const actor = (req?.header('X-Actor') as string) ?? 'steward@local';
    return { headers: { 'X-Actor': actor } };
  }

  async get<T>(path: string, req?: Request): Promise<T> {
    const res = await firstValueFrom(this.http.get<T>(path, this.config(req)));
    return res.data;
  }

  async post<T>(path: string, body: unknown, req?: Request): Promise<T> {
    const res = await firstValueFrom(this.http.post<T>(path, body, this.config(req)));
    return res.data;
  }

  async put<T>(path: string, body: unknown, req?: Request): Promise<T> {
    const res = await firstValueFrom(this.http.put<T>(path, body, this.config(req)));
    return res.data;
  }

  async delete<T>(path: string, req?: Request): Promise<T> {
    const res = await firstValueFrom(this.http.delete<T>(path, this.config(req)));
    return res.data;
  }
}

