import 'package:flutter/material.dart';

import '../models/auth_result.dart';
import '../services/auth_service.dart';
import '../services/token_storage.dart';

enum AuthStatus { loading, authenticated, unauthenticated }

class AuthNotifier extends ChangeNotifier {
  AuthNotifier(this._authService, this._tokenStorage);

  final AuthService _authService;
  final TokenStorage _tokenStorage;

  AuthStatus status = AuthStatus.loading;
  AuthResult? _session;
  String? errorMessage;

  AuthResult? get session => _session;
  String? get token => _session?.token;

  Future<void> initialize() async {
    status = AuthStatus.loading;
    notifyListeners();
    try {
      final savedSession = await _authService.restoreSession();
      if (savedSession != null) {
        _session = savedSession;
        status = AuthStatus.authenticated;
      } else {
        status = AuthStatus.unauthenticated;
      }
    } catch (err) {
      errorMessage = err.toString();
      status = AuthStatus.unauthenticated;
    }
    notifyListeners();
  }

  Future<bool> login(String username, String password) async {
    status = AuthStatus.loading;
    notifyListeners();
    try {
      _session = await _authService.login(username: username, password: password);
      status = AuthStatus.authenticated;
      errorMessage = null;
      notifyListeners();
      return true;
    } catch (err) {
      errorMessage = err.toString();
      status = AuthStatus.unauthenticated;
      notifyListeners();
      return false;
    }
  }

  Future<void> logout() async {
    await _tokenStorage.clear();
    _session = null;
    status = AuthStatus.unauthenticated;
    notifyListeners();
  }
}
