import { Hono } from 'hono';
import { jwt } from 'hono/jwt';
import { sign } from 'hono/jwt';

type Bindings = {
  DB: D1Database;
  BUCKET: R2Bucket;
  JWT_SECRET: string;
  ADMIN_PASSWORD_HASH: string; // Store hashed password in environment
};

const app = new Hono<{ Bindings: Bindings }>();

// Public Route: Submit registration
app.post('/api/public/register', async (c) => {
  const body = await c.req.json();
  const id = crypto.randomUUID();

  // Basic validation
  if (!body.name || !body.phone || !body.gender) {
    return c.json({ error: 'Missing required fields' }, 400);
  }

  await c.env.DB.prepare(
    `INSERT INTO profiles (id, name, gender, age, city, caste, marital_status, education, occupation, height, phone, notes, status)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending')`
  ).bind(
    id, body.name, body.gender, body.age, body.city, body.caste,
    body.marital_status || 'Single', body.education, body.occupation,
    body.height || '-', body.phone, body.notes || ''
  ).run();

  return c.json({ success: true, id });
});

// Admin Login
app.post('/api/admin/login', async (c) => {
  const { email, password } = await c.req.json();

  // In a real app, you'd verify against DB and hash.
  // For this simplified migration, we check against env vars.
  if (email === 'admin@rishtanikah.app' && password === c.env.ADMIN_PASSWORD_HASH) {
    const payload = {
      sub: 'admin',
      exp: Math.floor(Date.now() / 1000) + 60 * 60 * 24, // 24h
    };
    const token = await sign(payload, c.env.JWT_SECRET);
    return c.json({ token, name: 'Administrator' });
  }

  return c.json({ error: 'Invalid credentials' }, 401);
});

// Protected Admin Routes
app.use('/api/admin/*', (c, next) => {
  const auth = jwt({ secret: c.env.JWT_SECRET });
  return auth(c, next);
});

// Get Stats
app.get('/api/admin/stats', async (c) => {
  const stats = await c.env.DB.prepare(`
    SELECT
      count(*) as total,
      sum(case when status = 'approved' then 1 else 0 end) as approved,
      sum(case when status = 'pending' then 1 else 0 end) as pending,
      sum(case when gender = 'male' then 1 else 0 end) as male,
      sum(case when gender = 'female' then 1 else 0 end) as female
    FROM profiles
  `).first();
  return c.json(stats);
});

// Get All Profiles
app.get('/api/admin/profiles', async (c) => {
  const { results } = await c.env.DB.prepare("SELECT * FROM profiles ORDER BY created_at DESC").all();
  return c.json(results);
});

// Approve/Reject Profile
app.post('/api/admin/profiles/:id/status', async (c) => {
  const id = c.req.param('id');
  const { status } = await c.req.json();

  // Auto-generate reg_no if approved and not exists
  if (status === 'approved') {
    const profile = await c.env.DB.prepare("SELECT registration_no FROM profiles WHERE id = ?").bind(id).first();
    if (!profile.registration_no) {
      const count = await c.env.DB.prepare("SELECT count(*) as count FROM profiles WHERE registration_no IS NOT NULL").first();
      const nextNo = `RN-${(Number(count.count) + 1).toString().padStart(5, '0')}`;
      await c.env.DB.prepare("UPDATE profiles SET status = ?, registration_no = ? WHERE id = ?")
        .bind(status, nextNo, id).run();
      return c.json({ success: true, registration_no: nextNo });
    }
  }

  await c.env.DB.prepare("UPDATE profiles SET status = ? WHERE id = ?").bind(status, id).run();
  return c.json({ success: true });
});

export default app;
