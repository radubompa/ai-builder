import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { ComponentManifest } from './manifest';

@Injectable({ providedIn: 'root' })
export class ComponentCatalogApi {
  private readonly http = inject(HttpClient);
  private readonly endpoint = '/api/v1/components';

  list() {
    return this.http.get<ComponentManifest[]>(this.endpoint);
  }

  create(manifest: ComponentManifest) {
    return this.http.post<ComponentManifest>(this.endpoint, manifest);
  }
}
