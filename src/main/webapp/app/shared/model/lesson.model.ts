import { ISkill } from 'app/shared/model/skill.model';

export interface ILesson {
  id?: number;
  title?: string;
  order?: number;
  skill?: ISkill | null;
}

export const defaultValue: Readonly<ILesson> = {};
