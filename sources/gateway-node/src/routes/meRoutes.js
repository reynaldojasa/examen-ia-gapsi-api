const express = require('express');

const router = express.Router();

/** GET /me — perfil del usuario autenticado (datos ya extraídos del ID Token por authMiddleware). */
router.get('/me', (req, res) => {
  res.json({
    userId: req.user.userId,
    name: req.user.name,
    email: req.user.email,
  });
});

module.exports = router;
