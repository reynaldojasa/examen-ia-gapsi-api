/**
 * seed.js — Datos semilla para la colección `tasks` en Firestore.
 * Fase 2 (Dev). KISS: script plano, sin framework de migraciones (YAGNI para este alcance).
 *
 * Requisitos:
 *   - Variable de entorno GOOGLE_APPLICATION_CREDENTIALS apuntando a un service account JSON
 *     con permisos de Firestore (o ejecutar con `gcloud auth application-default login`).
 *   - npm install (en esta carpeta) antes de correr.
 *
 * Uso:
 *   node seed.js                  -> crea 25 tareas para el usuario demo
 *   node seed.js --clear          -> borra antes de volver a sembrar
 *   node seed.js --user <uid>     -> usa otro userId de prueba
 */

const admin = require('firebase-admin');

const DEMO_USER_ID = 'demo-user-001';
const TASK_COUNT = 25;
const COLLECTION = 'tasks';

function parseArgs(argv) {
  const args = { clear: false, user: DEMO_USER_ID };
  for (let i = 0; i < argv.length; i += 1) {
    if (argv[i] === '--clear') args.clear = true;
    if (argv[i] === '--user') {
      args.user = argv[i + 1];
      i += 1;
    }
  }
  return args;
}

function buildSampleTasks(userId, count) {
  const now = Date.now();
  const titles = [
    'Revisar correos pendientes',
    'Preparar presentación de avance',
    'Actualizar documentación del API',
    'Reunión de seguimiento con el equipo',
    'Corregir bug reportado en QA',
    'Diseñar wireframes de la nueva pantalla',
    'Configurar pipeline de CI/CD',
    'Escribir pruebas unitarias',
    'Desplegar versión de staging',
    'Investigar librería de componentes UI',
  ];

  const tasks = [];
  for (let i = 0; i < count; i += 1) {
    const title = `${titles[i % titles.length]} #${i + 1}`;
    // createdAt escalonado hacia atrás en el tiempo (los más nuevos primero al ordenar desc)
    const createdAtMs = now - i * 1000 * 60 * 37; // ~37 min de separación entre tareas
    tasks.push({
      title,
      description: `Tarea de ejemplo generada por seed.js (#${i + 1}) para pruebas de scroll infinito.`,
      completed: i % 4 === 0, // 1 de cada 4 marcada como completada, para ver el tachado
      userId,
      createdAt: admin.firestore.Timestamp.fromMillis(createdAtMs),
    });
  }
  return tasks;
}

async function clearExisting(db, userId) {
  const snapshot = await db.collection(COLLECTION).where('userId', '==', userId).get();
  if (snapshot.empty) return 0;
  const batch = db.batch();
  snapshot.docs.forEach((doc) => batch.delete(doc.ref));
  await batch.commit();
  return snapshot.size;
}

async function seed() {
  const args = parseArgs(process.argv.slice(2));

  admin.initializeApp({
    credential: admin.credential.applicationDefault(),
  });
  const db = admin.firestore();

  if (args.clear) {
    const deleted = await clearExisting(db, args.user);
    console.log(`Eliminadas ${deleted} tareas previas de userId=${args.user}`);
  }

  const tasks = buildSampleTasks(args.user, TASK_COUNT);
  const batch = db.batch();
  tasks.forEach((task) => {
    const ref = db.collection(COLLECTION).doc(); // id autogenerado por el sistema
    batch.set(ref, task);
  });
  await batch.commit();

  console.log(`Creadas ${tasks.length} tareas de ejemplo para userId=${args.user}`);
  console.log('Usa este userId en pruebas manuales (Postman) suplantando el sub del token.');
}

seed()
  .then(() => process.exit(0))
  .catch((err) => {
    console.error('Error al sembrar datos:', err);
    process.exit(1);
  });
