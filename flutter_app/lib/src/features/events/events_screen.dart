import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../models/event.dart';
import '../../providers/auth_notifier.dart';
import '../../providers/events_notifier.dart';
import '../../widgets/event_card.dart';
import 'event_detail_screen.dart';

class EventsScreen extends StatefulWidget {
  const EventsScreen({super.key});

  @override
  State<EventsScreen> createState() => _EventsScreenState();
}

class _EventsScreenState extends State<EventsScreen> {
  @override
  void initState() {
    super.initState();
    Future<void>.delayed(Duration.zero, () {
      context.read<EventsNotifier>().refresh();
    });
  }

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthNotifier>();
    final notifier = context.watch<EventsNotifier>();
    final events = notifier.events;

    return Scaffold(
      appBar: AppBar(
        title: Text('Hola, ${auth.session?.user.fullName ?? 'Eventos'}'),
        actions: [
          IconButton(
            onPressed: () => context.read<AuthNotifier>().logout(),
            icon: const Icon(Icons.logout),
            tooltip: 'Cerrar sesión',
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: () => context.read<EventsNotifier>().refresh(),
        child: ListView.separated(
          padding: const EdgeInsets.all(16),
          itemBuilder: (context, index) {
            final hasError = notifier.errorMessage != null;
            if (hasError && index == 0) {
              return Container(
                width: double.infinity,
                padding: const EdgeInsets.all(12),
                margin: const EdgeInsets.only(bottom: 12),
                decoration: BoxDecoration(
                  color: Theme.of(context).colorScheme.errorContainer,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Row(
                  children: [
                    Icon(Icons.error_outline, color: Theme.of(context).colorScheme.error),
                    const SizedBox(width: 8),
                    Expanded(child: Text(notifier.errorMessage!)),
                  ],
                ),
              );
            }
            final offset = (notifier.errorMessage != null) ? 1 : 0;
            if (index - offset >= events.length) {
              if (!notifier.hasMore) {
                return const SizedBox.shrink();
              }
              context.read<EventsNotifier>().loadMore();
              return const Padding(
                padding: EdgeInsets.symmetric(vertical: 16),
                child: Center(child: CircularProgressIndicator()),
              );
            }
            final Event event = events[index - offset];
            return EventCard(
              event: event,
              onTap: () {
                Navigator.of(context).pushNamed(
                  EventDetailScreen.routeName,
                  arguments: EventDetailArgs(eventId: event.id, initialEvent: event),
                );
              },
            );
          },
          separatorBuilder: (_, __) => const SizedBox(height: 12),
          itemCount: (notifier.hasMore ? events.length + 1 : events.length) + (notifier.errorMessage != null ? 1 : 0),
        ),
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: notifier.isLoading ? null : () => context.read<EventsNotifier>().refresh(),
        icon: const Icon(Icons.refresh),
        label: const Text('Recargar'),
      ),
    );
  }
}
