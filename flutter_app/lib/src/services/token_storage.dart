import 'dart:convert';

import 'package:shared_preferences/shared_preferences.dart';

abstract class TokenStorage {
  Future<void> saveSession({required String token, Map<String, dynamic>? user});
  Future<(String token, Map<String, dynamic>? user)?> readSession();
  Future<void> clear();
}

class SharedPreferencesTokenStorage implements TokenStorage {
  SharedPreferencesTokenStorage(this._prefs);

  final SharedPreferences _prefs;
  static const _tokenKey = 'auth_token';
  static const _userKey = 'auth_user';

  @override
  Future<void> saveSession({required String token, Map<String, dynamic>? user}) async {
    await _prefs.setString(_tokenKey, token);
    if (user != null) {
      await _prefs.setString(_userKey, jsonEncode(user));
    }
  }

  @override
  Future<(String token, Map<String, dynamic>? user)?> readSession() async {
    final token = _prefs.getString(_tokenKey);
    if (token == null) {
      return null;
    }
    final userJson = _prefs.getString(_userKey);
    return (
      token,
      userJson != null ? jsonDecode(userJson) as Map<String, dynamic> : null,
    );
  }

  @override
  Future<void> clear() async {
    await _prefs.remove(_tokenKey);
    await _prefs.remove(_userKey);
  }
}
