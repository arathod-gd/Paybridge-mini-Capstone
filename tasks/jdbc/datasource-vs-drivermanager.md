# DataSource vs DriverManager

## DriverManager

`DriverManager` is the basic JDBC way to open a connection.
You pass URL, username, and password directly when you need a connection.

Advantages:

- very simple
- good for small projects and learning
- no extra setup required

Disadvantages:

- connection details are usually repeated or managed manually
- harder to swap connection strategies
- no built-in pooling

## DataSource

`DataSource` is a higher-level way to get database connections.
Instead of calling `DriverManager` directly, the application asks a `DataSource` for a connection.

Advantages:

- cleaner separation of configuration from application code
- easier to test and inject
- often used with connection pools in real applications

Disadvantages:

- slightly more setup
- can feel heavier for a very small console project

## My conclusion

For this capstone, `DriverManager` is enough because the project is small and the goal is to learn JDBC basics.
For larger applications, `DataSource` is better because it scales better and works well with dependency injection and pooling.
