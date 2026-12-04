INSERT INTO categories (name, description) VALUES
    ('Trabajo', 'Proyectos laborales y entregables'),
    ('Personal', 'Tareas del hogar y vida personal'),
    ('Estudio', 'Cursos, lecturas y prácticas');

INSERT INTO tasks (title, description, completed, created_at) VALUES
    ('Configurar Spring Boot', 'Inicializar estructura de TaskFlow API', FALSE, CURRENT_TIMESTAMP),
    ('Estudiar IoC y Beans', 'Comprender la inyección de dependencias', FALSE, CURRENT_TIMESTAMP);
