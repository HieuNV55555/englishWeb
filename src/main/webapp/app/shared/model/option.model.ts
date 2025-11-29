import { IQuestion } from 'app/shared/model/question.model';

export interface IOption {
  id?: number;
  text?: string;
  isCorrect?: boolean;
  question?: IQuestion | null;
}

export const defaultValue: Readonly<IOption> = {
  isCorrect: false,
};
