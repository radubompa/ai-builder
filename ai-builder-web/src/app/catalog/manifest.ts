export const componentTypes = ['SKILL', 'MCP_SERVER', 'HARNESS'] as const;
export type ComponentType = (typeof componentTypes)[number];

export interface ComponentManifest {
  id: string;
  name: string;
  version: string;
  type: ComponentType;
  description: string;
}

export interface CatalogError {
  code: string;
  message: string;
  fieldErrors: Partial<Record<keyof ComponentManifest, string>>;
}
