const buildApp = require('./app');
const config = require('./config');

const app = buildApp();

app.listen(config.port, () => {
  // eslint-disable-next-line no-console
  console.log(`Gateway escuchando en http://localhost:${config.port}`);
});
