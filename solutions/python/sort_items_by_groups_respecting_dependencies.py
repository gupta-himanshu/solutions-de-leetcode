"""
Problem 1203. Sort Items by Groups Respecting Dependencies

There are n items each belonging to zero or one of m groups where group[i] is the group that the i-th item belongs to
and it's equal to -1 if the i-th item belongs to no group. The items and the groups are zero indexed. A group can have
no item belonging to it.
Return a sorted list of the items such that:
- The items that belong to the same group are next to each other in the sorted list.
- There are some relations between these items where beforeItems[i] is a list containing all the items that should
come before the i-th item in the sorted array (to the left of the i-th item).
Return any solution if there is more than one solution and return an empty list if there is no solution.


Example 1:
Input: n = 8, m = 2, group = [-1,-1,1,0,0,1,0,-1], beforeItems = [[],[6],[5],[6],[3,6],[],[],[]]
Output: [6,3,4,1,5,2,0,7]

Example 2:
Input: n = 8, m = 2, group = [-1,-1,1,0,0,1,0,-1], beforeItems = [[],[6],[5],[6],[3],[],[4],[]]
Output: []
Explanation: This is the same as example 1 except that 4 needs to be before 6 in the sorted list.


Constraints:
- 1 <= m <= n <= 3 * 10^4
- group.length == beforeItems.length == n
- -1 <= group[i] <= m - 1
- 0 <= beforeItems[i].length <= n - 1
- 0 <= beforeItems[i][j] <= n - 1
- i != beforeItems[i][j]
- beforeItems[i] does not contain duplicates elements.
"""
class Solution:
    def sortItems(self, n: int, m: int, group: list[int], beforeItems: list[list[int]]) -> list[int]:
        total = n + 2 * m
        gate_in = lambda g: n + 2 * g
        gate_out = lambda g: n + 2 * g + 1
        adj = [[] for _ in range(total)]

        for item, g in enumerate(group):
            if g >= 0:
                adj[gate_in(g)].append(item)
                adj[item].append(gate_out(g))

        for item, prereqs in enumerate(beforeItems):
            gi = group[item]
            for p in prereqs:
                gp = group[p]
                if gp == gi and gi >= 0:
                    adj[p].append(item)
                else:
                    src = p if gp < 0 else gate_out(gp)
                    dst = item if gi < 0 else gate_in(gi)
                    adj[src].append(dst)

        state = bytearray(total)
        post = []
        for root in range(total):
            if state[root]:
                continue
            state[root] = 1
            stack = [(root, iter(adj[root]))]
            while stack:
                node, it = stack[-1]
                nxt = next(it, None)
                if nxt is None:
                    stack.pop()
                    state[node] = 2
                    post.append(node)
                elif state[nxt] == 1:
                    return []
                elif state[nxt] == 0:
                    state[nxt] = 1
                    stack.append((nxt, iter(adj[nxt])))

        rank = [0] * total
        for pos, node in enumerate(reversed(post)):
            rank[node] = pos

        key = lambda i: (rank[i] if group[i] < 0 else rank[gate_in(group[i])], rank[i])
        return sorted(range(n), key=key)
