import 'dart:convert';

import 'package:flutter/foundation.dart' show TargetPlatform, defaultTargetPlatform, kIsWeb;
import 'package:http/http.dart' as http;

class ApiClient {
  ApiClient({
    http.Client? httpClient,
    String? baseUrl,
  })  : _httpClient = httpClient ?? http.Client(),
        _baseUri = _normalizeBaseUri(
          baseUrl ?? const String.fromEnvironment('API_BASE_URL', defaultValue: 'http://localhost:8080'),
        );

  final http.Client _httpClient;
  final Uri _baseUri;

  static Uri _normalizeBaseUri(String url) {
    final uri = Uri.parse(url);
    if (!kIsWeb && (uri.host == 'localhost' || uri.host == '127.0.0.1')) {
      switch (defaultTargetPlatform) {
        case TargetPlatform.android:
          return uri.replace(host: '10.0.2.2');
        case TargetPlatform.iOS:
        case TargetPlatform.macOS:
        case TargetPlatform.windows:
        case TargetPlatform.linux:
        case TargetPlatform.fuchsia:
          return uri;
      }
    }
    return uri;
  }

  Uri _resolve(String path, [Map<String, dynamic>? queryParameters]) {
    final sanitized = path.startsWith('/') ? path : '/$path';
    final resolved = _baseUri.resolve(sanitized);
    return resolved.replace(queryParameters: queryParameters);
  }

  Future<http.Response> post(
    String path, {
    Map<String, String>? headers,
    Object? body,
  }) {
    return _httpClient.post(
      _resolve(path),
      headers: {
        'Content-Type': 'application/json',
        if (headers != null) ...headers,
      },
      body: body,
    );
  }

  Future<http.Response> get(
    String path, {
    Map<String, String>? headers,
    Map<String, dynamic>? queryParameters,
  }) {
    return _httpClient.get(
      _resolve(path, queryParameters),
      headers: headers,
    );
  }

  Map<String, dynamic> decodeBody(http.Response response) {
    if (response.body.isEmpty) {
      return <String, dynamic>{};
    }
    return jsonDecode(utf8.decode(response.bodyBytes)) as Map<String, dynamic>;
  }
}
