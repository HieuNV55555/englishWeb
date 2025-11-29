import { ICourse } from 'app/shared/model/course.model';

export interface ISkill {
  id?: number;
  title?: string;
  description?: string | null;
  icon?: string | null;
  color?: string | null;
  course?: ICourse | null;
}

export const defaultValue: Readonly<ISkill> = {};
