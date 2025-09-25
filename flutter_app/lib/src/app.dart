import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import 'features/auth/login_screen.dart';
import 'features/events/event_detail_screen.dart';
import 'features/events/events_screen.dart';
import 'providers/auth_notifier.dart';
import 'providers/events_notifier.dart';
import 'services/auth_service.dart';
import 'services/event_service.dart';
import 'services/token_storage.dart';
import 'theme.dart';

class EventApp extends StatelessWidget {
  const EventApp({
    super.key,
    required this.authService,
    required this.eventService,
    required this.tokenStorage,
  });

  final AuthService authService;
  final EventService eventService;
  final TokenStorage tokenStorage;

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        Provider<AuthService>.value(value: authService),
        Provider<EventService>.value(value: eventService),
        Provider<TokenStorage>.value(value: tokenStorage),
        ChangeNotifierProvider<AuthNotifier>(
          create: (_) => AuthNotifier(authService, tokenStorage)..initialize(),
        ),
        ChangeNotifierProxyProvider<AuthNotifier, EventsNotifier>(
          create: (_) => EventsNotifier(eventService),
          update: (_, auth, notifier) => (notifier ?? EventsNotifier(eventService))
            ..updateAuth(auth),
        ),
      ],
      child: Consumer<AuthNotifier>(
        builder: (context, auth, _) {
          return MaterialApp(
            debugShowCheckedModeBanner: false,
            title: 'Eventos',
            theme: buildThemeData(),
            onGenerateRoute: (settings) {
              if (settings.name == EventDetailScreen.routeName) {
                final args = settings.arguments as EventDetailArgs;
                return MaterialPageRoute(
                  builder: (_) => EventDetailScreen(args: args),
                );
              }
              return MaterialPageRoute(
                builder: (_) => _buildHome(auth),
              );
            },
          );
        },
      ),
    );
  }

  Widget _buildHome(AuthNotifier auth) {
    switch (auth.status) {
      case AuthStatus.loading:
        return const Scaffold(
          body: Center(child: CircularProgressIndicator()),
        );
      case AuthStatus.authenticated:
        return const EventsScreen();
      case AuthStatus.unauthenticated:
      default:
        return const LoginScreen();
    }
  }
}
