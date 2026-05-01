import project from 'app/entities/project/project.reducer';
import task from 'app/entities/task/task.reducer';
import workLog from 'app/entities/work-log/work-log.reducer';
import report from 'app/entities/report/report.reducer';
import reportComment from 'app/entities/report-comment/report-comment.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  project,
  task,
  workLog,
  report,
  reportComment,
  /* jhipster-needle-add-reducer-combine - JHipster will add reducer here */
};

export default entitiesReducers;
