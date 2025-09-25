import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'src/app.dart';
import 'src/services/api_client.dart';
import 'src/services/auth_service.dart';
import 'src/services/event_service.dart';
import 'src/services/token_storage.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  final prefs = await SharedPreferences.getInstance();

  final apiClient = ApiClient();
  final tokenStorage = SharedPreferencesTokenStorage(prefs);
  final authService = AuthService(apiClient, tokenStorage);
  final eventService = EventService(apiClient);

  runApp(EventApp(
    authService: authService,
    eventService: eventService,
    tokenStorage: tokenStorage,
  ));
}
