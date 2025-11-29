export interface ICourse {
  id?: number;
  title?: string;
  description?: string | null;
  level?: string | null;
  language?: string | null;
}

export const defaultValue: Readonly<ICourse> = {};
