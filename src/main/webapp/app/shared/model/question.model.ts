import { ILesson } from 'app/shared/model/lesson.model';
import { QuestionType } from 'app/shared/model/enumerations/question-type.model';

export interface IQuestion {
  id?: number;
  text?: string;
  type?: keyof typeof QuestionType;
  audioUrl?: string | null;
  correctAnswer?: string | null;
  lesson?: ILesson | null;
}

export const defaultValue: Readonly<IQuestion> = {};
