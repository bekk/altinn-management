# Let an exact id give access to the list with the same id

## Status

Accepted. Partly supersedes
[Control access lists with the resource prefixes](2026-11-25-control-access-lists-with-the-resource-prefixes.md).

## Context

[Control access lists with the resource prefixes](2026-11-25-control-access-lists-with-the-resource-prefixes.md) lets a
caller use the lists whose ids start with one of its `resources` prefixes. An `exact` id gives no access to lists,
since it names one resource, not a list. So a team with only `exact` ids cannot use lists, not even for its own
resources.

## Decision

An `exact` id also gives access to the list with the same id. A caller with the `exact` id `my-resource` may see and
change the list `my-resource`, and connect it to the resource `my-resource`.

The rest of the earlier decision is unchanged.

## Consequences

- A team with only `exact` ids can use lists: one for each of its resources, with the same id as the resource.
- A team gets only lists whose id it already has as a resource, since a prefix that covers the list also covers the
  resource with the same id.
- A team that has a list only through an `exact` id can connect it only to the resource with the same id. A team whose
  prefix covers the list can still connect it to other resources under that prefix.
