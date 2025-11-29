import course from 'app/entities/course/course.reducer';
import skill from 'app/entities/skill/skill.reducer';
import lesson from 'app/entities/lesson/lesson.reducer';
import question from 'app/entities/question/question.reducer';
import option from 'app/entities/option/option.reducer';
import studentProgress from 'app/entities/student-progress/student-progress.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  course,
  skill,
  lesson,
  question,
  option,
  studentProgress,
  /* jhipster-needle-add-reducer-combine - JHipster will add reducer here */
};

export default entitiesReducers;
