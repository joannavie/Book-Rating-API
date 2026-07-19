$env:JAVA_HOME = "C:\Users\prassai\.jdk\jdk-17.0.16"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

$goal = if ($args.Count -gt 0) { $args[0] } else { "spring-boot:run" }
mvn $goal
