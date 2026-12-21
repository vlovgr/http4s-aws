# Credentials

Requests are signed using @:api(com.magine.http4s.aws.Credentials) returned by a @:api(com.magine.http4s.aws.CredentialsProvider). In most cases, picking `CredentialsProvider.default` is the right choice, since it ensures the application can be run in most environments. Note that some providers require a `Client` in order to request credentials.

```scala mdoc:compile-only
import cats.effect.IO
import cats.effect.Resource
import com.magine.http4s.aws.CredentialsProvider
import org.http4s.ember.client.EmberClientBuilder

val provider: Resource[IO, CredentialsProvider[IO]] =
  for {
    client <- EmberClientBuilder.default[IO].build
    provider <- CredentialsProvider.default(client)
  } yield provider
```

The default provider uses the first of the following providers which is able to return credentials. Once a provider returns credentials, subsequent requests continue to use the same provider, without trying the other providers again. The providers can also be used separately on their own.

| Provider               | Source                                                                                          |
| ---------------------- | ----------------------------------------------------------------------------------------------- |
| `systemProperties`     | The `aws.accessKeyId`, `aws.secretAccessKey` and `aws.sessionToken` system properties.          |
| `environmentVariables` | The `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY` and `AWS_SESSION_TOKEN` environment variables. |
| `credentialsFile`      | A profile in the shared credentials file (`~/.aws/credentials` by default).                     |
| `containerEndpoint`    | HTTP endpoint, e.g. on Amazon ECS, Amazon EKS or AWS Fargate.                                   |

- For `credentialsFile`, the file is set with `AWS_SHARED_CREDENTIALS_FILE` and the profile with `AWS_PROFILE`, or with the `aws.sharedCredentialsFile` and `aws.profile` system properties.
- For `containerEndpoint`, the endpoint is set with `AWS_CONTAINER_CREDENTIALS_RELATIVE_URI` or `AWS_CONTAINER_CREDENTIALS_FULL_URI`, as described in [container credentials](https://docs.aws.amazon.com/sdkref/latest/guide/feature-container-credentials.html). Credentials are refreshed in the background before they expire.

## CLI Applications

For command-line applications, there are providers which read profiles from `~/.aws/config` and share cached temporary credentials with the AWS CLI in `~/.aws/cli/cache`.

- `CredentialsProvider.securityTokenService` requests temporary credentials from the Security Token Service (STS) by assuming the `role_arn` of the profile. When new credentials are needed, it prompts for a token code for the `mfa_serial` of the profile.
- `CredentialsProvider.singleSignOn` reads temporary credentials for single sign-on (SSO) profiles, as cached by the AWS CLI. The provider does not refresh SSO credentials.

```scala mdoc:compile-only
import cats.effect.IO
import cats.effect.Resource
import com.magine.http4s.aws.CredentialsProvider
import org.http4s.ember.client.EmberClientBuilder

val provider: Resource[IO, CredentialsProvider[IO]] =
  for {
    client <- EmberClientBuilder.default[IO].build
    provider <- CredentialsProvider.securityTokenService(client).toResource
  } yield provider
```

The profile is read from `AWS_PROFILE` or the `aws.profile` system property, unless an @:api(com.magine.http4s.aws.AwsProfileName) is provided. Token codes are read from the console by default, unless a @:api(com.magine.http4s.aws.TokenCodeProvider) is provided.

## Static Credentials

Use `CredentialsProvider.static` to always return the same @:api(com.magine.http4s.aws.Credentials), for example in tests.

```scala mdoc:compile-only
import cats.effect.IO
import com.magine.http4s.aws.Credentials
import com.magine.http4s.aws.Credentials.AccessKeyId
import com.magine.http4s.aws.Credentials.SecretAccessKey
import com.magine.http4s.aws.CredentialsProvider

val provider: CredentialsProvider[IO] =
  CredentialsProvider.static(
    Credentials(
      AccessKeyId("AKIAIOSFODNN7EXAMPLE"),
      SecretAccessKey("wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY"),
      sessionToken = None
    )
  )
```
