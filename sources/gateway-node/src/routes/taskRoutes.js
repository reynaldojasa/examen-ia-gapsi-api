const express = require('express');
const ServiceClientAdapter = require('../adapters/ServiceClientAdapter');
const { toDisplayDate, toDisplayTime } = require('../utils/dateFormatter');

const router = express.Router();
const serviceClient = new ServiceClientAdapter();

/** Traduce la forma interna del Service (createdAt ISO) a la forma pública exigida por el examen. */
function toPublicTask(task) {
  return {
    id: task.id,
    title: task.title,
    description: task.description,
    completed: task.completed,
    createdDate: toDisplayDate(task.createdAt),
    createdTime: toDisplayTime(task.createdAt),
  };
}

// GET /tasks?limit=&cursor=
router.get('/', async (req, res, next) => {
  try {
    const limit = req.query.limit ? parseInt(req.query.limit, 10) : 20;
    const cursor = req.query.cursor;
    const page = await serviceClient.listTasks(req.user.userId, { limit, cursor });
    res.json({
      items: page.items.map(toPublicTask),
      nextCursor: page.nextCursor,
    });
  } catch (err) {
    next(err);
  }
});

// POST /tasks
router.post('/', async (req, res, next) => {
  try {
    const { title, description } = req.body || {};
    if (!title || typeof title !== 'string' || !title.trim()) {
      return res.status(400).json({ code: 'VALIDATION_ERROR', message: 'El título es obligatorio' });
    }
    const task = await serviceClient.createTask(req.user.userId, { title, description });
    res.status(201).json(toPublicTask(task));
  } catch (err) {
    next(err);
  }
});

// PATCH /tasks/:id
router.patch('/:id', async (req, res, next) => {
  try {
    const { title, description, completed } = req.body || {};
    const task = await serviceClient.updateTask(req.user.userId, req.params.id, {
      title,
      description,
      completed,
    });
    res.json(toPublicTask(task));
  } catch (err) {
    next(err);
  }
});

// DELETE /tasks/:id
router.delete('/:id', async (req, res, next) => {
  try {
    await serviceClient.deleteTask(req.user.userId, req.params.id);
    res.status(204).send();
  } catch (err) {
    next(err);
  }
});

module.exports = router;
