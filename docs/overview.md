# Overview

Http4s AWS is a pure Scala library for using [AWS](https://aws.amazon.com) services with [http4s](https://http4s.org), which works on the JVM, Scala.js, and Scala Native. Requests are signed using [AWS Signature Version 4](https://docs.aws.amazon.com/IAM/latest/UserGuide/reference_aws-signing.html), without relying on the AWS SDK. In particular, the following features are supported.

- [Signing](signing.md) of requests using an http4s middleware, including [chunked uploads](signing.md#chunked-uploads).
- [Presigning](signing.md#presigning-requests) of requests, e.g. to share temporary access to Amazon S3 objects.
- [Credentials](credentials.md) from different sources, including when deployed on AWS services.
- Temporary [credentials](credentials.md#cli-applications) from STS (with MFA) and SSO, shared with the AWS CLI.
- Amazon S3 [multipart uploads](services/s3.md#multipart-uploads) are supported using the `http4s-aws-s3` module.

See [A Scala Alternative to AWS SDK for Java](https://vlovgr.se/posts/http4s-aws) for the motivation behind the library.

Documentation is kept up-to-date, currently documenting v@VERSION@ on Scala @SCALA_DOCS_VERSION@.

## Getting Started

To get started with [sbt](https://scala-sbt.org), add the following lines to your `build.sbt` file.

```scala
libraryDependencies ++= Seq(
  "@ORGANIZATION@" %% "http4s-aws" % "@VERSION@",
  "@ORGANIZATION@" %% "http4s-aws-s3" % "@VERSION@"
)
```

Published for Scala @SCALA_PUBLISH_VERSIONS@, Scala.js @SCALA_JS_MAJOR_MINOR_VERSION@ and Scala Native @SCALA_NATIVE_MAJOR_MINOR_VERSION@.

For changes between versions, please refer to the [release notes](https://github.com/vlovgr/http4s-aws/releases).

For Scala.js or Scala Native, replace the `%%` with `%%%` above.

## Dependencies

Refer to the table below for dependencies and version support across modules.

| Module          | Dependencies                                                                                                       | Scala                          |
| --------------- | ------------------------------------------------------------------------------------------------------------------ | ------------------------------ |
| `http4s-aws`    | aws-regions @AWS_REGIONS_VERSION@, cats-parse @CATS_PARSE_VERSION@, circe @CIRCE_VERSION@, http4s @HTTP4S_VERSION@ | Scala @SCALA_PUBLISH_VERSIONS@ |
| `http4s-aws-s3` | `http4s-aws` and fs2-data @FS2_DATA_VERSION@, literally @LITERALLY_VERSION@                                        | Scala @SCALA_PUBLISH_VERSIONS@ |

For Scala.js and Scala Native version support, refer to the following table.

| Module          | Scala.js                                                                 | Scala Native                                                                     |
| --------------- | ------------------------------------------------------------------------ | -------------------------------------------------------------------------------- |
| `http4s-aws`    | Scala.js @SCALA_JS_MAJOR_MINOR_VERSION@ (Scala @SCALA_PUBLISH_VERSIONS@) | Scala Native @SCALA_NATIVE_MAJOR_MINOR_VERSION@ (Scala @SCALA_PUBLISH_VERSIONS@) |
| `http4s-aws-s3` | Scala.js @SCALA_JS_MAJOR_MINOR_VERSION@ (Scala @SCALA_PUBLISH_VERSIONS@) | Scala Native @SCALA_NATIVE_MAJOR_MINOR_VERSION@ (Scala @SCALA_PUBLISH_VERSIONS@) |

## Compatibility

Backwards binary-compatibility for the library is guaranteed between minor and patch versions.

Version `@MAJOR_VERSION@.a.b` is backwards binary-compatible with `@MAJOR_VERSION@.c.d` for any `a.b > c.d`.

Note binary-compatibility is not guaranteed between milestone releases.

## Signatures

Stable release artifacts are signed with the [`70D9 54F0 7731 8AC0`](https://keys.openpgp.org/search?q=EC5BECA40BCDA4FF5F024D0170D954F077318AC0) key.

## Snapshots

To use the latest snapshot release, add the following lines to your `build.sbt` file.

```scala
resolvers += Resolver.sonatypeCentralSnapshots

libraryDependencies += "@ORGANIZATION@" %% "http4s-aws" % "@SNAPSHOT_VERSION@"
```

## Participation

Everyone is expected to follow the [Typelevel Code of Conduct](https://typelevel.org/code-of-conduct/) as described [here](https://github.com/vlovgr/http4s-aws/blob/main/.github/CODE_OF_CONDUCT.md).

## License

The library is distributed under the [Apache License, Version 2.0](https://github.com/vlovgr/http4s-aws/blob/main/license.txt).

Created by [Viktor Rudebeck](https://github.com/vlovgr) at [Magine Pro](https://github.com/maginepro) and independently maintained since 2026.
